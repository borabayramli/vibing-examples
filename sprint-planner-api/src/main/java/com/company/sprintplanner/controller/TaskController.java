package com.company.sprintplanner.controller;

import com.company.sprintplanner.model.dto.*;
import com.company.sprintplanner.model.enums.TaskStatus;
import com.company.sprintplanner.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @RequestParam(required = false) Long sprintId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Long userId) {

        if (sprintId != null && userId != null) {
            return ResponseEntity.ok(taskService.getTasksByUserAndSprint(userId, sprintId));
        }
        if (sprintId != null && status != null) {
            return ResponseEntity.ok(taskService.getTasksBySprintAndStatus(sprintId, status));
        }
        if (sprintId != null) {
            return ResponseEntity.ok(taskService.getTasksBySprintId(sprintId));
        }
        if (userId != null) {
            return ResponseEntity.ok(taskService.getTasksByUser(userId));
        }
        return ResponseEntity.ok(taskService.getTasksBySprintId(null));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus status) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/assignments")
    public ResponseEntity<TaskAssignmentResponse> assignUser(@Valid @RequestBody TaskAssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.assignUser(request));
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<Void> removeAssignment(@PathVariable Long id) {
        taskService.removeAssignment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/assignments")
    public ResponseEntity<List<TaskAssignmentResponse>> getAssignments(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskAssignments(id));
    }
}
