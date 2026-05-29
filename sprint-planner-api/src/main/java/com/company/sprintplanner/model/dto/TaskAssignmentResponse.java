package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskAssignmentResponse {

    private Long id;
    private Long taskId;
    private Long userId;
    private String userFullName;
    private Role assignedRole;
}
