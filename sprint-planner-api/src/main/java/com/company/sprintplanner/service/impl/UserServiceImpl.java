package com.company.sprintplanner.service.impl;

import com.company.sprintplanner.exception.BusinessRuleException;
import com.company.sprintplanner.exception.ResourceNotFoundException;
import com.company.sprintplanner.model.dto.CapacityResponse;
import com.company.sprintplanner.model.dto.UserRequest;
import com.company.sprintplanner.model.dto.UserResponse;
import com.company.sprintplanner.model.entity.Task;
import com.company.sprintplanner.model.entity.TaskAssignment;
import com.company.sprintplanner.model.entity.User;
import com.company.sprintplanner.model.enums.Role;
import com.company.sprintplanner.repository.TaskAssignmentRepository;
import com.company.sprintplanner.repository.UserRepository;
import com.company.sprintplanner.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("BR-UNIQUE", "Bu e-posta adresi zaten kullanılıyor");
        }
        validateRoles(request.getRoles());

        User user = User.builder()
            .fullName(request.getFullName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword() != null ? request.getPassword() : "password123"))
            .roles(request.getRoles())
            .capacityHours(request.getCapacityHours())
            .active(request.getActive() != null ? request.getActive() : true)
            .build();

        return toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = findUserOrThrow(id);

        if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("BR-UNIQUE", "Bu e-posta adresi zaten kullanılıyor");
        }
        validateRoles(request.getRoles());

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRoles(request.getRoles());
        user.setCapacityHours(request.getCapacityHours());
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return toResponse(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getActiveUsers() {
        return userRepository.findByActiveTrue().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Kullanıcı", id);
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CapacityResponse> getSprintCapacities(Long sprintId) {
        List<User> activeUsers = userRepository.findByActiveTrue();
        return activeUsers.stream()
            .map(user -> buildCapacityResponse(user, sprintId))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CapacityResponse getUserCapacity(Long userId, Long sprintId) {
        User user = findUserOrThrow(userId);
        return buildCapacityResponse(user, sprintId);
    }

    private CapacityResponse buildCapacityResponse(User user, Long sprintId) {
        List<TaskAssignment> assignments = taskAssignmentRepository.findByUserIdAndSprintId(user.getId(), sprintId);

        Map<Role, BigDecimal> roleLoadMap = new EnumMap<>(Role.class);
        for (Role role : user.getRoles()) {
            roleLoadMap.put(role, BigDecimal.ZERO);
        }

        for (TaskAssignment assignment : assignments) {
            Task task = assignment.getTask();
            Role role = assignment.getAssignedRole();
            BigDecimal effort = switch (role) {
                case DEVELOPER -> task.getEffortDeveloper();
                case ANALYST -> task.getEffortAnalyst();
                case TESTER -> task.getEffortTester();
            };
            roleLoadMap.merge(role, effort, BigDecimal::add);
        }

        BigDecimal totalLoad = roleLoadMap.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        double usagePercentage = user.getCapacityHours().compareTo(BigDecimal.ZERO) > 0
            ? totalLoad.divide(user.getCapacityHours(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue()
            : 0.0;

        List<CapacityResponse.RoleLoad> roleLoads = roleLoadMap.entrySet().stream()
            .map(e -> CapacityResponse.RoleLoad.builder().role(e.getKey()).load(e.getValue()).build())
            .collect(Collectors.toList());

        return CapacityResponse.builder()
            .userId(user.getId())
            .userFullName(user.getFullName())
            .capacityHours(user.getCapacityHours())
            .totalLoad(totalLoad)
            .usagePercentage(usagePercentage)
            .overloaded(totalLoad.compareTo(user.getCapacityHours()) > 0)
            .roleLoads(roleLoads)
            .build();
    }

    private void validateRoles(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new BusinessRuleException("BR-ROLE-01", "Her kullanıcının en az bir rolü olmalıdır");
        }
        if (roles.size() > 3) {
            throw new BusinessRuleException("BR-ROLE-02", "En fazla 3 rol atanabilir");
        }
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı", id));
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .roles(user.getRoles())
            .capacityHours(user.getCapacityHours())
            .active(user.getActive())
            .admin(user.getAdmin())
            .build();
    }
}
