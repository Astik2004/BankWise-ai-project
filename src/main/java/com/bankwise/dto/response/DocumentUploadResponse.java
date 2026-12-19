package com.bankwise.dto.response;

import com.bankwise.entity.DocumentStatus;
import lombok.Builder;

@Builder
public record DocumentUploadResponse(
        String id,
        String title,
        DocumentStatus status
) {
}