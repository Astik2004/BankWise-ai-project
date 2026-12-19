package com.bankwise.dto.request;

import jakarta.validation.constraints.Size;

public record CreateConversationRequest(
        @Size(max = 120, message = "Conversation title must not exceed 120 characters")
        String title
) {
}