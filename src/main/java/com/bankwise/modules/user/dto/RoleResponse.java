package com.bankwise.modules.user.dto;

import java.time.Instant;

public record RoleResponse(
        String id,
        String name,
        String description,
        Instant createdAt
) {
}
