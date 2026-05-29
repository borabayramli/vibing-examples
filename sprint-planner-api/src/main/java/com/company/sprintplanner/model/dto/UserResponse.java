package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Role;
import lombok.*;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private Set<Role> roles;
    private BigDecimal capacityHours;
    private Boolean active;
    private Boolean admin;
}
