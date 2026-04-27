package com.shopflow.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CartItemResponse {
    private Long id;
    private Long productId;
    private String productNom;
    private Double prix;
    private Integer quantite;
    private Double sousTotal;
}
