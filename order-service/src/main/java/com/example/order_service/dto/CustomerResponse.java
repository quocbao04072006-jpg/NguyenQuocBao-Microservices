package com.example.order_service.dto;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String role,
        String status
) {}
