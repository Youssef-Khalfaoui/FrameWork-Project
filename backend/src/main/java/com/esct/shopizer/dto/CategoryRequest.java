package com.esct.shopizer.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category code is required")
        @Size(max = 50)
        String code,

        @NotBlank(message = "Category name is required")
        @Size(max = 120)
        String name,

        @Size(max = 500)
        String description,

        @Min(value = 0, message = "Sort order must be >= 0")
        Integer sortOrder,

        Boolean visible,

        @NotNull(message = "Store ID is required")
        Long storeId
) {
}
