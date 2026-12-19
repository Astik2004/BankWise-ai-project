package com.bankwise.modules.auth.dto;

import com.bankwise.modules.user.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UserResponse user
) {
    public AuthResponse(String accessToken, String tokenType) {
        this(accessToken, tokenType, null);
    }
}
