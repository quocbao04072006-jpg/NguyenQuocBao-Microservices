package com.example.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "Mã khách hàng không được để trống") Long customerId,
        @NotBlank(message = "Địa chỉ giao hàng không được để trống") @Size(max = 500, message = "Địa chỉ tối đa 500 ký tự") String shippingAddress,
        String voucherCode,
        @NotEmpty(message = "Đơn hàng phải có ít nhất một sản phẩm") List<@Valid OrderItemRequest> items
) {}
