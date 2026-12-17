package com.example.order_service.dto;

import java.util.List;

public record OrderCancelledEvent(
        String eventId,
        Long orderId,
        List<OrderItemEvent> items
) {
    public record OrderItemEvent(Long productId, Long variantId, Integer quantity) {}
}
