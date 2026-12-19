package com.bankwise.dto.response;

import com.bankwise.entity.AccountStatus;

import java.time.Instant;
import java.util.Set;

public record UserResponse(
        String id,
        String email,
        String firstName,
        String lastName,
        Set<String> roles,
        AccountStatus status,
        boolean emailVerified,
        Instant createdAt
) {
}