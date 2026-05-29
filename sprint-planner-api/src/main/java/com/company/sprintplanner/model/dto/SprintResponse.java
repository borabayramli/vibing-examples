package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.SprintStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SprintResponse {

    private Long id;
    private String name;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    private SprintStatus status;
    private int totalTasks;
    private BigDecimal totalEffort;
    private int completedTasks;
    private double completionPercentage;
}
