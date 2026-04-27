package com.shopflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_variant")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductVariant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private String attribut;
    private String valeur;
    private Integer stockSupplementaire;
    private Double prixDelta;
}
