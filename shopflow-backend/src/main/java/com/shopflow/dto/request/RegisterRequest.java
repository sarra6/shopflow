package com.shopflow.dto.request;

import com.shopflow.entity.enums.Role;
import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegisterRequest {
    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 8)
    private String password;

    private String prenom;
    private String nom;

    @NotNull
    private Role role;
    private String nomBoutique;
    private String descriptionBoutique;
}
