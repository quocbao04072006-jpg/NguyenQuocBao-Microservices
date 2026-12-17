package com.example.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "Mã sản phẩm không được để trống") Long productId,
        Long variantId,
        @NotNull(message = "Số lượng không được để trống") @Min(value = 1, message = "Số lượng tối thiểu là 1") Integer quantity
) {}
