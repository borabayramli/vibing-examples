package com.company.sprintplanner.service.impl;

import com.company.sprintplanner.exception.BusinessRuleException;
import com.company.sprintplanner.exception.ResourceNotFoundException;
import com.company.sprintplanner.model.dto.SprintRequest;
import com.company.sprintplanner.model.dto.SprintResponse;
import com.company.sprintplanner.model.entity.Sprint;
import com.company.sprintplanner.model.entity.Task;
import com.company.sprintplanner.model.enums.SprintStatus;
import com.company.sprintplanner.model.enums.TaskStatus;
import com.company.sprintplanner.repository.SprintRepository;
import com.company.sprintplanner.repository.TaskRepository;
import com.company.sprintplanner.service.SprintService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;

    @Override
    public SprintResponse createSprint(SprintRequest request) {
        validateSprintDates(request);

        Sprint sprint = Sprint.builder()
            .name(request.getName())
            .goal(request.getGoal())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .status(SprintStatus.PLANNED)
            .build();

        return toResponse(sprintRepository.save(sprint));
    }

    @Override
    public SprintResponse updateSprint(Long id, SprintRequest request) {
        Sprint sprint = findSprintOrThrow(id);

        if (sprint.getStatus() == SprintStatus.COMPLETED) {
            throw new BusinessRuleException("BR-01", "Tamamlanmış sprint düzenlenemez");
        }

        validateSprintDates(request);

        sprint.setName(request.getName());
        sprint.setGoal(request.getGoal());
        sprint.setStartDate(request.getStartDate());
        sprint.setEndDate(request.getEndDate());

        if (request.getStatus() != null) {
            sprint.setStatus(request.getStatus());
        }

        return toResponse(sprintRepository.save(sprint));
    }

    @Override
    @Transactional(readOnly = true)
    public SprintResponse getSprintById(Long id) {
        return toResponse(findSprintOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintResponse> getAllSprints() {
        return sprintRepository.findAllByOrderByStartDateDesc().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public SprintResponse activateSprint(Long id) {
        Sprint sprint = findSprintOrThrow(id);

        if (sprintRepository.findByStatusAndIdNot(SprintStatus.ACTIVE, id).isPresent()) {
            throw new BusinessRuleException("FR-05", "Aynı anda yalnızca bir aktif sprint olabilir");
        }

        sprint.setStatus(SprintStatus.ACTIVE);
        return toResponse(sprintRepository.save(sprint));
    }

    @Override
    public SprintResponse completeSprint(Long id) {
        Sprint sprint = findSprintOrThrow(id);

        if (sprint.getStatus() != SprintStatus.ACTIVE) {
            throw new BusinessRuleException("BR-SPRINT", "Yalnızca aktif sprint tamamlanabilir");
        }

        sprint.setStatus(SprintStatus.COMPLETED);
        return toResponse(sprintRepository.save(sprint));
    }

    @Override
    public void deleteSprint(Long id) {
        Sprint sprint = findSprintOrThrow(id);

        if (sprint.getStatus() == SprintStatus.ACTIVE) {
            throw new BusinessRuleException("BR-SPRINT", "Aktif sprint silinemez");
        }

        sprintRepository.delete(sprint);
    }

    private void validateSprintDates(SprintRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessRuleException("BR-06", "Sprint bitiş tarihi başlangıçtan önce olamaz");
        }
    }

    private Sprint findSprintOrThrow(Long id) {
        return sprintRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sprint", id));
    }

    private SprintResponse toResponse(Sprint sprint) {
        List<Task> tasks = taskRepository.findBySprintId(sprint.getId());
        int totalTasks = tasks.size();
        int completedTasks = (int) tasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.DONE)
            .count();

        BigDecimal totalEffort = tasks.stream()
            .map(Task::getTotalEffort)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        double completionPercentage = totalTasks > 0
            ? (double) completedTasks / totalTasks * 100
            : 0.0;

        return SprintResponse.builder()
            .id(sprint.getId())
            .name(sprint.getName())
            .goal(sprint.getGoal())
            .startDate(sprint.getStartDate())
            .endDate(sprint.getEndDate())
            .status(sprint.getStatus())
            .totalTasks(totalTasks)
            .totalEffort(totalEffort)
            .completedTasks(completedTasks)
            .completionPercentage(completionPercentage)
            .build();
    }
}
