package com.example.promotion_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VoucherRequest(
        @NotBlank(message = "Mã voucher không được để trống") @Size(max = 255) String code,
        @NotBlank(message = "Loại giảm giá không được để trống") String discountType,
        @NotNull(message = "Giá trị giảm không được để trống") @DecimalMin(value = "0.01", inclusive = true) BigDecimal discountValue,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal minimumOrderAmount,
        BigDecimal maximumDiscountAmount,
        @Min(value = 1, message = "Giới hạn sử dụng phải lớn hơn 0") Integer usageLimit,
        LocalDateTime startsAt,
        LocalDateTime expiresAt,
        Boolean active
) {}
