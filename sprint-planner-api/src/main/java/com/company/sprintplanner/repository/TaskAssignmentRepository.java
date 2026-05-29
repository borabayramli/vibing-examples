package com.company.sprintplanner.repository;

import com.company.sprintplanner.model.entity.TaskAssignment;
import com.company.sprintplanner.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, Long> {

    List<TaskAssignment> findByTaskId(Long taskId);

    List<TaskAssignment> findByUserId(Long userId);

    @Query("SELECT ta FROM TaskAssignment ta WHERE ta.user.id = :userId AND ta.task.sprint.id = :sprintId")
    List<TaskAssignment> findByUserIdAndSprintId(@Param("userId") Long userId, @Param("sprintId") Long sprintId);

    @Query("SELECT ta FROM TaskAssignment ta WHERE ta.user.id = :userId AND ta.task.sprint.id = :sprintId AND ta.assignedRole = :role")
    List<TaskAssignment> findByUserIdAndSprintIdAndRole(@Param("userId") Long userId,
                                                        @Param("sprintId") Long sprintId,
                                                        @Param("role") Role role);

    Optional<TaskAssignment> findByTaskIdAndUserIdAndAssignedRole(Long taskId, Long userId, Role assignedRole);

    boolean existsByTaskIdAndUserIdAndAssignedRole(Long taskId, Long userId, Role assignedRole);
}
