package com.company.sprintplanner.controller;

import com.company.sprintplanner.model.dto.LoginRequest;
import com.company.sprintplanner.model.dto.LoginResponse;
import com.company.sprintplanner.model.entity.User;
import com.company.sprintplanner.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401)
                .body(LoginResponse.builder().message("Geçersiz e-posta veya şifre").build());
        }

        if (!user.getActive()) {
            return ResponseEntity.status(403)
                .body(LoginResponse.builder().message("Hesap pasif durumda").build());
        }

        return ResponseEntity.ok(LoginResponse.builder()
            .id(user.getId())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .roles(user.getRoles())
            .admin(user.getAdmin())
            .message("Giriş başarılı")
            .build());
    }
}
