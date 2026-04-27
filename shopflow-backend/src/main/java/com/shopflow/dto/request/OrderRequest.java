package com.shopflow.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class OrderRequest {
    @NotNull
    private Long addressId;
}
