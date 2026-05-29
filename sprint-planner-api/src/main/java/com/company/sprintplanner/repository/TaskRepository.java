package com.company.sprintplanner.repository;

import com.company.sprintplanner.model.entity.Task;
import com.company.sprintplanner.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findBySprintId(Long sprintId);

    List<Task> findBySprintIdAndStatus(Long sprintId, TaskStatus status);

    @Query("SELECT t FROM Task t JOIN t.assignments a WHERE a.user.id = :userId AND t.sprint.id = :sprintId")
    List<Task> findByAssignedUserAndSprint(@Param("userId") Long userId, @Param("sprintId") Long sprintId);

    @Query("SELECT t FROM Task t JOIN t.assignments a WHERE a.user.id = :userId")
    List<Task> findByAssignedUser(@Param("userId") Long userId);

    int countBySprintId(Long sprintId);

    int countBySprintIdAndStatus(Long sprintId, TaskStatus status);
}
