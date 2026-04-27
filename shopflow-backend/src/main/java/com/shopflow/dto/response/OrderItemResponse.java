package com.shopflow.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class OrderItemResponse {
    private Long productId;
    private String productNom;
    private Integer quantite;
    private Double prixUnitaire;
}
