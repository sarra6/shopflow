package com.shopflow.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CartResponse {
    private Long id;
    private List<CartItemResponse> items;
    private Double sousTotal;
    private Double remise;
    private Double fraisLivraison;
    private Double totalTTC;
    private String couponCode;
}
