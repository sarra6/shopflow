package com.shopflow.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductRequest {
    @NotBlank
    private String nom;

    private String description;

    @NotNull @Positive
    private Double prix;

    private Double prixPromo;

    @NotNull @Min(0)
    private Integer stock;

    private List<Long> categoryIds;
    private List<String> images;
}