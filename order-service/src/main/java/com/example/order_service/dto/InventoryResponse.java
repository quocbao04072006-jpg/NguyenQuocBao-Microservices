package com.example.order_service.dto;

public record InventoryResponse(
        Long id,
        Long variantId,
        Integer quantity,
        Integer reservedQuantity,
        Integer reorderLevel
) {}
