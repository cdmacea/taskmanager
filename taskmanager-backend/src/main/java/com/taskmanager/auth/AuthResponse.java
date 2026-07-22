package com.taskmanager.auth;

import java.util.UUID;

public record AuthResponse(
        String token,
        UUID userId,
        String name,
        String email
) {
}
