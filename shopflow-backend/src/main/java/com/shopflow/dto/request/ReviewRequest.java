package com.shopflow.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class ReviewRequest {
    @NotNull
    private Long productId;

    @NotNull @Min(1) @Max(5)
    private Integer note;

    private String commentaire;
}
