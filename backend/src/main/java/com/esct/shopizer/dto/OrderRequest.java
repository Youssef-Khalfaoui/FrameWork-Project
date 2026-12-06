package com.esct.shopizer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @Size(max = 40)
        String orderNumber,

        @NotBlank(message = "Shipping address is required")
        @Size(max = 250)
        String shippingAddress,

        @NotNull(message = "Store ID is required")
        Long storeId,

        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        List<OrderLineInput> items
) {
    public record OrderLineInput(
            @NotNull(message = "Product ID is required")
            Long productId,

            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity
    ) {
    }
}
