package com.example.inventory_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(
        String eventId,
        Long orderId,
        Long customerId,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        List<OrderItemEvent> items
) {
    public record OrderItemEvent(Long productId, Long variantId, Integer quantity) {}
}
