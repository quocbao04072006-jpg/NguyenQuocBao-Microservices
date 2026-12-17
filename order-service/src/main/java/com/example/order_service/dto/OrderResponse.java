package com.example.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String status,
        BigDecimal totalAmount,
        String shippingAddress,
        String voucherCode,
        BigDecimal discountAmount,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
) {
    public record OrderItemResponse(Long id, Long productId, Long variantId, Integer quantity, BigDecimal unitPrice) {}
}
