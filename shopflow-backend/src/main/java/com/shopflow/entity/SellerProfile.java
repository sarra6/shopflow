package com.shopflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seller_profile")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class SellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;  // ← User au lieu de Product

    private String nomBoutique;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String logo;
    private Double note;
}