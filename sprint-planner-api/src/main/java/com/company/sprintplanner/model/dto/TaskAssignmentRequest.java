package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskAssignmentRequest {

    @NotNull(message = "Task ID zorunludur")
    private Long taskId;

    @NotNull(message = "Kullanıcı ID zorunludur")
    private Long userId;

    @NotNull(message = "Atama rolü zorunludur")
    private Role assignedRole;
}
