package com.example.customer_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "Tên không được để trống") @Size(max = 255) String name,
        @NotBlank(message = "Email không được để trống") @Email(message = "Email không hợp lệ") @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @NotBlank(message = "Mật khẩu không được để trống") @Size(min = 6, max = 255) String password,
        @Size(max = 30) String role,
        @Size(max = 30) String status
) {}
