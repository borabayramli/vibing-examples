package com.company.sprintplanner.service;

import com.company.sprintplanner.model.dto.*;
import com.company.sprintplanner.model.enums.TaskStatus;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    TaskResponse updateTask(Long id, TaskRequest request);

    TaskResponse getTaskById(Long id);

    List<TaskResponse> getTasksBySprintId(Long sprintId);

    List<TaskResponse> getTasksBySprintAndStatus(Long sprintId, TaskStatus status);

    List<TaskResponse> getTasksByUser(Long userId);

    List<TaskResponse> getTasksByUserAndSprint(Long userId, Long sprintId);

    TaskResponse updateTaskStatus(Long id, TaskStatus status);

    void deleteTask(Long id);

    TaskAssignmentResponse assignUser(TaskAssignmentRequest request);

    void removeAssignment(Long assignmentId);

    List<TaskAssignmentResponse> getTaskAssignments(Long taskId);
}
