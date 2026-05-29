package com.company.sprintplanner.service;

import com.company.sprintplanner.model.dto.SprintRequest;
import com.company.sprintplanner.model.dto.SprintResponse;

import java.util.List;

public interface SprintService {

    SprintResponse createSprint(SprintRequest request);

    SprintResponse updateSprint(Long id, SprintRequest request);

    SprintResponse getSprintById(Long id);

    List<SprintResponse> getAllSprints();

    SprintResponse activateSprint(Long id);

    SprintResponse completeSprint(Long id);

    void deleteSprint(Long id);
}
