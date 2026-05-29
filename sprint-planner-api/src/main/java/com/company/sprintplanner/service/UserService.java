package com.company.sprintplanner.service;

import com.company.sprintplanner.model.dto.CapacityResponse;
import com.company.sprintplanner.model.dto.UserRequest;
import com.company.sprintplanner.model.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserRequest request);

    UserResponse updateUser(Long id, UserRequest request);

    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    List<UserResponse> getActiveUsers();

    void deleteUser(Long id);

    List<CapacityResponse> getSprintCapacities(Long sprintId);

    CapacityResponse getUserCapacity(Long userId, Long sprintId);
}
