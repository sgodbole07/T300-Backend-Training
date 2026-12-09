package com.example.orders.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OrderRequest(
        @NotBlank
        @Pattern(regexp = "electronics|clothing", message = "category must be one of: electronics, clothing")
        String category,

        @NotNull(message = "quantity is required")
        Integer quantity
) {}
