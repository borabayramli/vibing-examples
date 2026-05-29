package com.company.sprintplanner.config;

import com.company.sprintplanner.model.entity.*;
import com.company.sprintplanner.model.enums.*;
import com.company.sprintplanner.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        log.info("Başlangıç verileri yükleniyor...");

        // Kullanıcılar
        User ali = userRepository.save(User.builder()
            .fullName("Ali Yılmaz")
            .email("ali@company.com")
            .password(passwordEncoder.encode("password123"))
            .roles(Set.of(Role.DEVELOPER))
            .capacityHours(new BigDecimal("40"))
            .active(true)
            .build());

        User ayse = userRepository.save(User.builder()
            .fullName("Ayşe Demir")
            .email("ayse@company.com")
            .password(passwordEncoder.encode("password123"))
            .roles(Set.of(Role.ANALYST, Role.TESTER))
            .capacityHours(new BigDecimal("32"))
            .active(true)
            .build());

        User veli = userRepository.save(User.builder()
            .fullName("Veli Kaya")
            .email("veli@company.com")
            .password(passwordEncoder.encode("password123"))
            .roles(Set.of(Role.DEVELOPER))
            .capacityHours(new BigDecimal("40"))
            .active(true)
            .build());

        User zeynep = userRepository.save(User.builder()
            .fullName("Zeynep Ak")
            .email("zeynep@company.com")
            .password(passwordEncoder.encode("password123"))
            .roles(Set.of(Role.TESTER))
            .capacityHours(new BigDecimal("32"))
            .active(true)
            .build());

        User admin = userRepository.save(User.builder()
            .fullName("Admin Kullanıcı")
            .email("admin@company.com")
            .password(passwordEncoder.encode("admin123"))
            .roles(Set.of(Role.DEVELOPER, Role.ANALYST, Role.TESTER))
            .admin(true)
            .capacityHours(new BigDecimal("40"))
            .active(true)
            .build());

        // Sprint
        Sprint sprint = sprintRepository.save(Sprint.builder()
            .name("Sprint 24")
            .goal("Login modülü ve sprint planlama ekranı tamamlanacak")
            .startDate(LocalDate.of(2026, 5, 26))
            .endDate(LocalDate.of(2026, 6, 9))
            .status(SprintStatus.ACTIVE)
            .build());

        Sprint sprint2 = sprintRepository.save(Sprint.builder()
            .name("Sprint 25")
            .goal("Raporlama ve dashboard geliştirmeleri")
            .startDate(LocalDate.of(2026, 6, 9))
            .endDate(LocalDate.of(2026, 6, 23))
            .status(SprintStatus.PLANNED)
            .build());

        // Task'lar
        Task task1 = taskRepository.save(Task.builder()
            .title("Login API geliştirme")
            .description("JWT tabanlı authentication endpoint'leri")
            .sprint(sprint)
            .status(TaskStatus.IN_PROGRESS)
            .priority(Priority.HIGH)
            .effortDeveloper(new BigDecimal("8"))
            .effortAnalyst(new BigDecimal("4"))
            .effortTester(new BigDecimal("6"))
            .build());

        Task task2 = taskRepository.save(Task.builder()
            .title("Sprint planlama ekranı")
            .description("Kapasite paneli ve task board görünümü")
            .sprint(sprint)
            .status(TaskStatus.TODO)
            .priority(Priority.HIGH)
            .effortDeveloper(new BigDecimal("16"))
            .effortAnalyst(new BigDecimal("6"))
            .effortTester(new BigDecimal("8"))
            .build());

        Task task3 = taskRepository.save(Task.builder()
            .title("Kullanıcı yönetimi CRUD")
            .description("Kullanıcı oluşturma, düzenleme, silme işlemleri")
            .sprint(sprint)
            .status(TaskStatus.DONE)
            .priority(Priority.MEDIUM)
            .effortDeveloper(new BigDecimal("6"))
            .effortAnalyst(new BigDecimal("3"))
            .effortTester(new BigDecimal("4"))
            .build());

        Task task4 = taskRepository.save(Task.builder()
            .title("Veritabanı şema tasarımı")
            .description("Entity ilişkileri ve migration scriptleri")
            .sprint(sprint)
            .status(TaskStatus.DONE)
            .priority(Priority.CRITICAL)
            .effortDeveloper(new BigDecimal("4"))
            .effortAnalyst(new BigDecimal("8"))
            .effortTester(new BigDecimal("0"))
            .build());

        // Atamalar
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task1).user(ali).assignedRole(Role.DEVELOPER).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task1).user(ayse).assignedRole(Role.ANALYST).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task1).user(zeynep).assignedRole(Role.TESTER).build());

        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task2).user(ali).assignedRole(Role.DEVELOPER).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task2).user(veli).assignedRole(Role.DEVELOPER).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task2).user(ayse).assignedRole(Role.ANALYST).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task2).user(ayse).assignedRole(Role.TESTER).build());

        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task3).user(veli).assignedRole(Role.DEVELOPER).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task3).user(ayse).assignedRole(Role.ANALYST).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task3).user(zeynep).assignedRole(Role.TESTER).build());

        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task4).user(ali).assignedRole(Role.DEVELOPER).build());
        taskAssignmentRepository.save(TaskAssignment.builder()
            .task(task4).user(ayse).assignedRole(Role.ANALYST).build());

        log.info("Başlangıç verileri yüklendi: {} kullanıcı, {} sprint, {} task",
            userRepository.count(), sprintRepository.count(), taskRepository.count());
    }
}
