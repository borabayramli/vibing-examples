package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.SprintStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SprintRequest {

    @NotBlank(message = "Sprint adı zorunludur")
    private String name;

    private String goal;

    @NotNull(message = "Başlangıç tarihi zorunludur")
    private LocalDate startDate;

    @NotNull(message = "Bitiş tarihi zorunludur")
    private LocalDate endDate;

    private SprintStatus status;
}
