package com.company.sprintplanner.controller;

import com.company.sprintplanner.model.dto.CapacityResponse;
import com.company.sprintplanner.model.dto.UserRequest;
import com.company.sprintplanner.model.dto.UserResponse;
import com.company.sprintplanner.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestParam(required = false) Boolean active) {
        if (Boolean.TRUE.equals(active)) {
            return ResponseEntity.ok(userService.getActiveUsers());
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/capacity")
    public ResponseEntity<CapacityResponse> getUserCapacity(
            @PathVariable Long id,
            @RequestParam Long sprintId) {
        return ResponseEntity.ok(userService.getUserCapacity(id, sprintId));
    }

    @GetMapping("/capacities")
    public ResponseEntity<List<CapacityResponse>> getSprintCapacities(@RequestParam Long sprintId) {
        return ResponseEntity.ok(userService.getSprintCapacities(sprintId));
    }
}
