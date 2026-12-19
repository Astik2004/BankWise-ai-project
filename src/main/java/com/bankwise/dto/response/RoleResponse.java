package com.bankwise.dto.response;

import java.time.Instant;

public record RoleResponse(
        String id,
        String name,
        String description,
        Instant createdAt
) {
}
