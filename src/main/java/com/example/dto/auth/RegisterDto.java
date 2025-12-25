package com.example.dto.auth;

public record RegisterDto(
        String username,
        String password,
        String email
) {
}
