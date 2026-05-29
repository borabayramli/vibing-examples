package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Priority;
import com.company.sprintplanner.model.enums.TaskStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskRequest {

    @NotBlank(message = "Task başlığı zorunludur")
    private String title;

    private String description;

    private Long sprintId;

    private TaskStatus status;

    private Priority priority;

    @DecimalMin(value = "0.0", message = "Efor negatif olamaz")
    private BigDecimal effortDeveloper;

    @DecimalMin(value = "0.0", message = "Efor negatif olamaz")
    private BigDecimal effortAnalyst;

    @DecimalMin(value = "0.0", message = "Efor negatif olamaz")
    private BigDecimal effortTester;
}
