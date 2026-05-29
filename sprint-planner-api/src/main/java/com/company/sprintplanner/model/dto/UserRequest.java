package com.company.sprintplanner.model.dto;

import com.company.sprintplanner.model.enums.Role;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {

    @NotBlank(message = "Ad soyad zorunludur")
    private String fullName;

    @NotBlank(message = "E-posta zorunludur")
    @Email(message = "Geçerli bir e-posta adresi giriniz")
    private String email;

    private String password;

    @NotEmpty(message = "En az bir rol seçilmelidir")
    @Size(max = 3, message = "En fazla 3 rol seçilebilir")
    private Set<Role> roles;

    @NotNull(message = "Kapasite zorunludur")
    @DecimalMin(value = "0.0", message = "Kapasite negatif olamaz")
    private BigDecimal capacityHours;

    private Boolean active = true;
}
