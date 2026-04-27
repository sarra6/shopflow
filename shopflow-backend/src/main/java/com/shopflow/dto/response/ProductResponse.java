package com.shopflow.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String nom;
    private String description;
    private Double prix;
    private Double prixPromo;
    private Integer stock;
    private Boolean actif;
    private LocalDateTime dateCreation;
    private List<String> categories;
    private List<String> images;
    private Double noteMoyenne;
}
