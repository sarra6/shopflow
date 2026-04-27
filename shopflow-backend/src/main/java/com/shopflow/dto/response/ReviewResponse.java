package com.shopflow.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private String customerNom;
    private Integer note;
    private String commentaire;
    private LocalDateTime dateCreation;
}