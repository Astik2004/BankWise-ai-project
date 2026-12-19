package com.bankwise.dto.response;

import com.bankwise.entity.Citation;

import java.util.List;
import java.util.UUID;

public record ChatResponse(
        UUID conversationId,
        UUID messageId,
        String answer,
        List<Citation> citations
) {
}