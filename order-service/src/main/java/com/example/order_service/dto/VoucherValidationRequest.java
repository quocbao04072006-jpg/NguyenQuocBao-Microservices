package com.example.order_service.dto;

import java.math.BigDecimal;

public record VoucherValidationRequest(String code, BigDecimal orderAmount) {}
