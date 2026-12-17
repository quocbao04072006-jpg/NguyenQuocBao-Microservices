package com.example.customer_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        Long userId,
        @NotBlank(message = "Tên không được để trống") @Size(max = 255) String name,
        @NotBlank(message = "Email không được để trống") @Email(message = "Email không hợp lệ") String email,
        @Size(max = 30) String phone,
        @NotBlank(message = "Tiêu đề không được để trống") @Size(max = 255) String subject,
        @NotBlank(message = "Nội dung không được để trống") String message
) {}
