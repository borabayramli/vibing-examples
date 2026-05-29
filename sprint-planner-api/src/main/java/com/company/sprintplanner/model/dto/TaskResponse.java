package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Priority;
import com.company.sprintplanner.model.enums.TaskStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private Long sprintId;
    private String sprintName;
    private TaskStatus status;
    private Priority priority;
    private BigDecimal effortDeveloper;
    private BigDecimal effortAnalyst;
    private BigDecimal effortTester;
    private BigDecimal totalEffort;
    private List<TaskAssignmentResponse> assignments;
    private Long createdById;
    private String createdByName;
    private boolean deletable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
