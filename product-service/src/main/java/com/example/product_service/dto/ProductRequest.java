package com.example.product_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 150, message = "Tên sản phẩm tối đa 150 ký tự")
        String name,
        @NotNull(message = "Giá không được để trống")
        @DecimalMin(value = "0.01", inclusive = true, message = "Giá phải lớn hơn 0")
        BigDecimal price,
        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 0, message = "Số lượng không được âm")
        Integer quantity,
        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
        String description,
        Boolean active,
        Long categoryId,
        Long brandId
) {}
