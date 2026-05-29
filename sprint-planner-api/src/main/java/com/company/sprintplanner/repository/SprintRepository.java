package com.company.sprintplanner.repository;

import com.company.sprintplanner.model.entity.Sprint;
import com.company.sprintplanner.model.enums.SprintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {

    List<Sprint> findByStatus(SprintStatus status);

    Optional<Sprint> findByStatusAndIdNot(SprintStatus status, Long id);

    boolean existsByStatus(SprintStatus status);

    List<Sprint> findAllByOrderByStartDateDesc();
}
