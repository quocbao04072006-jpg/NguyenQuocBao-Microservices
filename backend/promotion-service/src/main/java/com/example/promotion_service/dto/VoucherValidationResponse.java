package com.example.promotion_service.dto;

import java.math.BigDecimal;

public record VoucherValidationResponse(
        boolean valid,
        String code,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        String message
) {}
