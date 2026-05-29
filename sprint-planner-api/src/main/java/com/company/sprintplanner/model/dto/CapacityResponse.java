package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Role;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CapacityResponse {

    private Long userId;
    private String userFullName;
    private BigDecimal capacityHours;
    private BigDecimal totalLoad;
    private double usagePercentage;
    private boolean overloaded;
    private List<RoleLoad> roleLoads;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoleLoad {
        private Role role;
        private BigDecimal load;
    }
}
