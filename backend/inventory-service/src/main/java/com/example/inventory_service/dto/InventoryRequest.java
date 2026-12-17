package com.example.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InventoryRequest(
        @NotNull(message = "variantId không được để trống") Long variantId,
        @NotNull(message = "quantity không được để trống") @Min(value = 0, message = "Số lượng không được âm") Integer quantity,
        @Min(value = 0, message = "Số lượng giữ chỗ không được âm") Integer reservedQuantity,
        @Min(value = 0, message = "Mức cảnh báo không được âm") Integer reorderLevel
) {}
