package com.company.sprintplanner.model.entity;

import com.company.sprintplanner.model.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "task_assignments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"task_id", "user_id", "assigned_role"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "assigned_role", nullable = false)
    private Role assignedRole;
}
