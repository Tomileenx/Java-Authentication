package com.example.Auth.user;

public record ChangePasswordDto(
        String oldPassword,
        String newPassword
) {
}
