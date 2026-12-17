package com.example.promotion_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record VoucherValidationRequest(
        @NotBlank(message = "Mã voucher không được để trống") String code,
        @NotNull(message = "Tổng tiền đơn hàng không được để trống") @DecimalMin(value = "0.01") BigDecimal orderAmount
) {}
