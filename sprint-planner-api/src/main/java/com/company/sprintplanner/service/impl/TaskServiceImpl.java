package com.company.sprintplanner.service.impl;

import com.company.sprintplanner.exception.BusinessRuleException;
import com.company.sprintplanner.exception.ResourceNotFoundException;
import com.company.sprintplanner.model.dto.*;
import com.company.sprintplanner.model.entity.Sprint;
import com.company.sprintplanner.model.entity.Task;
import com.company.sprintplanner.model.entity.TaskAssignment;
import com.company.sprintplanner.model.entity.User;
import com.company.sprintplanner.model.enums.Role;
import com.company.sprintplanner.model.enums.SprintStatus;
import com.company.sprintplanner.model.enums.TaskStatus;
import com.company.sprintplanner.repository.SprintRepository;
import com.company.sprintplanner.repository.TaskAssignmentRepository;
import com.company.sprintplanner.repository.TaskRepository;
import com.company.sprintplanner.repository.UserRepository;
import com.company.sprintplanner.service.TaskService;
import com.company.sprintplanner.service.UserService;
import com.company.sprintplanner.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final SprintRepository sprintRepository;
    private final UserRepository userRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final UserService userService;
    private final SecurityUtil securityUtil;

    @Override
    public TaskResponse createTask(TaskRequest request) {
        Task task = Task.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .status(request.getStatus() != null ? request.getStatus() : TaskStatus.BACKLOG)
            .priority(request.getPriority())
            .effortDeveloper(request.getEffortDeveloper() != null ? request.getEffortDeveloper() : BigDecimal.ZERO)
            .effortAnalyst(request.getEffortAnalyst() != null ? request.getEffortAnalyst() : BigDecimal.ZERO)
            .effortTester(request.getEffortTester() != null ? request.getEffortTester() : BigDecimal.ZERO)
            .build();

        if (request.getSprintId() != null) {
            Sprint sprint = sprintRepository.findById(request.getSprintId())
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", request.getSprintId()));

            if (sprint.getStatus() == SprintStatus.COMPLETED) {
                throw new BusinessRuleException("BR-01", "Tamamlanmış sprint'e yeni task eklenemez");
            }
            task.setSprint(sprint);
        }

        securityUtil.getCurrentUser().ifPresent(task::setCreatedBy);
        validateEffort(request);
        return toResponse(taskRepository.save(task));
    }

    @Override
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTaskOrThrow(id);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());

        if (request.getEffortDeveloper() != null) task.setEffortDeveloper(request.getEffortDeveloper());
        if (request.getEffortAnalyst() != null) task.setEffortAnalyst(request.getEffortAnalyst());
        if (request.getEffortTester() != null) task.setEffortTester(request.getEffortTester());

        validateEffort(request);

        if (request.getSprintId() != null && !request.getSprintId().equals(
                task.getSprint() != null ? task.getSprint().getId() : null)) {
            Sprint sprint = sprintRepository.findById(request.getSprintId())
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", request.getSprintId()));
            if (sprint.getStatus() == SprintStatus.COMPLETED) {
                throw new BusinessRuleException("BR-01", "Tamamlanmış sprint'e task taşınamaz");
            }
            task.setSprint(sprint);
        }

        if (request.getStatus() != null) {
            validateStatusTransition(task, request.getStatus());
            task.setStatus(request.getStatus());
        }

        checkCapacityOnUpdate(task);
        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        return toResponse(findTaskOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksBySprintId(Long sprintId) {
        return taskRepository.findBySprintId(sprintId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksBySprintAndStatus(Long sprintId, TaskStatus status) {
        return taskRepository.findBySprintIdAndStatus(sprintId, status).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByUser(Long userId) {
        return taskRepository.findByAssignedUser(userId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByUserAndSprint(Long userId, Long sprintId) {
        return taskRepository.findByAssignedUserAndSprint(userId, sprintId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public TaskResponse updateTaskStatus(Long id, TaskStatus status) {
        Task task = findTaskOrThrow(id);
        validateStatusTransition(task, status);
        task.setStatus(status);
        return toResponse(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long id) {
        Task task = findTaskOrThrow(id);
        User currentUser = securityUtil.getCurrentUser()
            .orElseThrow(() -> new BusinessRuleException("AUTH", "Oturum bilgisi bulunamadı"));

        if (securityUtil.isAdmin(currentUser)) {
            taskRepository.delete(task);
            return;
        }

        if (task.getCreatedBy() == null || !task.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new BusinessRuleException("BR-DELETE-01", "Başka kullanıcının task'ını silemezsiniz");
        }

        boolean hasAssignments = !task.getAssignments().isEmpty();
        boolean isNotBacklog = task.getStatus() != TaskStatus.BACKLOG;

        if (hasAssignments || isNotBacklog) {
            throw new BusinessRuleException("BR-DELETE-02",
                "Üzerinde işlem yapılmış task silinemez (atama var veya durum değişmiş)");
        }

        taskRepository.delete(task);
    }

    @Override
    public TaskAssignmentResponse assignUser(TaskAssignmentRequest request) {
        Task task = findTaskOrThrow(request.getTaskId());
        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı", request.getUserId()));

        // BR-05: Pasif kullanıcıya yeni task atanamaz
        if (!user.getActive()) {
            throw new BusinessRuleException("BR-05", "Pasif kullanıcıya task atanamaz");
        }

        // BR-09: assignedRole, kullanıcının sahip olduğu rollerden biri olmalı
        if (!user.getRoles().contains(request.getAssignedRole())) {
            throw new BusinessRuleException("BR-ROLE-05",
                "Kullanıcı bu role sahip değil: " + request.getAssignedRole());
        }

        // Aynı atama zaten varsa hata ver
        if (taskAssignmentRepository.existsByTaskIdAndUserIdAndAssignedRole(
                request.getTaskId(), request.getUserId(), request.getAssignedRole())) {
            throw new BusinessRuleException("BR-ASSIGN",
                "Bu kullanıcı zaten bu task'a bu rolle atanmış");
        }

        // Kapasite kontrolü - atama yapıldıktan sonra kapasite aşılır mı?
        if (task.getSprint() != null) {
            checkCapacityForAssignment(user, task, request.getAssignedRole());
        }

        TaskAssignment assignment = TaskAssignment.builder()
            .task(task)
            .user(user)
            .assignedRole(request.getAssignedRole())
            .build();

        return toAssignmentResponse(taskAssignmentRepository.save(assignment));
    }

    @Override
    public void removeAssignment(Long assignmentId) {
        if (!taskAssignmentRepository.existsById(assignmentId)) {
            throw new ResourceNotFoundException("Atama", assignmentId);
        }
        taskAssignmentRepository.deleteById(assignmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskAssignmentResponse> getTaskAssignments(Long taskId) {
        return taskAssignmentRepository.findByTaskId(taskId).stream()
            .map(this::toAssignmentResponse)
            .collect(Collectors.toList());
    }

    private void validateStatusTransition(Task task, TaskStatus newStatus) {
        // BR-04: Task en az bir role ait efor içermeden IN_PROGRESS durumuna geçemez
        if (newStatus == TaskStatus.IN_PROGRESS) {
            BigDecimal totalEffort = task.getTotalEffort();
            if (totalEffort.compareTo(BigDecimal.ZERO) == 0) {
                throw new BusinessRuleException("BR-04",
                    "Task en az bir role ait efor içermeden IN_PROGRESS durumuna geçemez");
            }
        }
    }

    private void validateEffort(TaskRequest request) {
        // BR-02: Efor değerleri negatif olamaz
        if (request.getEffortDeveloper() != null && request.getEffortDeveloper().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("BR-02", "Efor değerleri negatif olamaz");
        }
        if (request.getEffortAnalyst() != null && request.getEffortAnalyst().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("BR-02", "Efor değerleri negatif olamaz");
        }
        if (request.getEffortTester() != null && request.getEffortTester().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("BR-02", "Efor değerleri negatif olamaz");
        }
    }

    private void checkCapacityForAssignment(User user, Task task, Role assignedRole) {
        Long sprintId = task.getSprint().getId();
        CapacityResponse capacity = userService.getUserCapacity(user.getId(), sprintId);

        BigDecimal additionalEffort = switch (assignedRole) {
            case DEVELOPER -> task.getEffortDeveloper();
            case ANALYST -> task.getEffortAnalyst();
            case TESTER -> task.getEffortTester();
        };

        BigDecimal newTotalLoad = capacity.getTotalLoad().add(additionalEffort);
        if (newTotalLoad.compareTo(user.getCapacityHours()) > 0) {
            throw new BusinessRuleException("BR-03",
                String.format("Kapasite aşımı! %s için toplam yük: %.1f / %.1f saat",
                    user.getFullName(), newTotalLoad.doubleValue(), user.getCapacityHours().doubleValue()));
        }
    }

    private void checkCapacityOnUpdate(Task task) {
        if (task.getSprint() == null) return;

        List<TaskAssignment> assignments = taskAssignmentRepository.findByTaskId(task.getId());
        for (TaskAssignment assignment : assignments) {
            User user = assignment.getUser();
            CapacityResponse capacity = userService.getUserCapacity(user.getId(), task.getSprint().getId());
            if (capacity.isOverloaded()) {
                throw new BusinessRuleException("BR-03",
                    String.format("Kapasite aşımı! %s için toplam yük: %.1f / %.1f saat",
                        user.getFullName(), capacity.getTotalLoad().doubleValue(),
                        capacity.getCapacityHours().doubleValue()));
            }
        }
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private TaskResponse toResponse(Task task) {
        List<TaskAssignmentResponse> assignments = task.getAssignments().stream()
            .map(this::toAssignmentResponse)
            .collect(Collectors.toList());

        boolean deletable = isDeletableByCurrentUser(task);

        return TaskResponse.builder()
            .id(task.getId())
            .title(task.getTitle())
            .description(task.getDescription())
            .sprintId(task.getSprint() != null ? task.getSprint().getId() : null)
            .sprintName(task.getSprint() != null ? task.getSprint().getName() : null)
            .status(task.getStatus())
            .priority(task.getPriority())
            .effortDeveloper(task.getEffortDeveloper())
            .effortAnalyst(task.getEffortAnalyst())
            .effortTester(task.getEffortTester())
            .totalEffort(task.getTotalEffort())
            .assignments(assignments)
            .createdById(task.getCreatedBy() != null ? task.getCreatedBy().getId() : null)
            .createdByName(task.getCreatedBy() != null ? task.getCreatedBy().getFullName() : null)
            .deletable(deletable)
            .createdAt(task.getCreatedAt())
            .updatedAt(task.getUpdatedAt())
            .build();
    }

    private boolean isDeletableByCurrentUser(Task task) {
        return securityUtil.getCurrentUser().map(currentUser -> {
            if (securityUtil.isAdmin(currentUser)) return true;
            if (task.getCreatedBy() == null) return false;
            if (!task.getCreatedBy().getId().equals(currentUser.getId())) return false;
            return task.getAssignments().isEmpty() && task.getStatus() == TaskStatus.BACKLOG;
        }).orElse(false);
    }

    private TaskAssignmentResponse toAssignmentResponse(TaskAssignment assignment) {
        return TaskAssignmentResponse.builder()
            .id(assignment.getId())
            .taskId(assignment.getTask().getId())
            .userId(assignment.getUser().getId())
            .userFullName(assignment.getUser().getFullName())
            .assignedRole(assignment.getAssignedRole())
            .build();
    }
}
