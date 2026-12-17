package com.example.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StockTransactionRequest(
        @NotNull(message = "variantId không được để trống") Long variantId,
        @NotNull(message = "quantity không được để trống") @Min(value = 1, message = "Số lượng phải lớn hơn 0") Integer quantity,
        @NotBlank(message = "Loại giao dịch không được để trống") String type,
        String referenceType,
        Long referenceId,
        Long userId,
        String note
) {}
