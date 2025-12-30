package com.example.Auth.user;

public record AdminResponseDto(
        Integer id,
        String email,
        String role
) {
}
