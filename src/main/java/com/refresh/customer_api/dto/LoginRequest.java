package com.refresh.customer_api.dto;

public record LoginRequest(
        String email,
        String password
) {}
