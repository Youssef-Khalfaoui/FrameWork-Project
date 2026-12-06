package com.esct.shopizer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record ProductRequest(
        @NotBlank(message = "SKU is required")
        @Size(max = 64)
        String sku,

        @NotBlank(message = "Product name is required")
        @Size(max = 160)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        BigDecimal price,

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity cannot be negative")
        Integer stockQuantity,

        Boolean active,

        @Size(max = 500)
        String imageUrl,

        @NotNull(message = "Store ID is required")
        Long storeId,

        Set<Long> categoryIds
) {
}
