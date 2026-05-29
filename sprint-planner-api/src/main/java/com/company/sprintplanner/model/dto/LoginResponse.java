package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Role;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private Long id;
    private String fullName;
    private String email;
    private Set<Role> roles;
    private Boolean admin;
    private String message;
}
