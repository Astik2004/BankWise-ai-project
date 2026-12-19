package com.bankwise.dto.response;

import com.bankwise.dto.response.UserResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UserResponse user
) {
    public AuthResponse(String accessToken, String tokenType) {
        this(accessToken, tokenType, null);
    }
}
