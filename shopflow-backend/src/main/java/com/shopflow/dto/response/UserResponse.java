package com.shopflow.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String prenom;
    private String nom;
    private String role;
    private Boolean actif;
}