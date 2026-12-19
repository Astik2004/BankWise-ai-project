package com.bankwise.modules.user.dto;

import com.bankwise.modules.user.domain.AccountStatus;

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