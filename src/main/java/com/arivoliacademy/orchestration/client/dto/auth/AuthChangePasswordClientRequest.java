package com.arivoliacademy.orchestration.client.dto.auth;

public record AuthChangePasswordClientRequest(String usernameOrEmail, String currentPassword, String newPassword) {
}
