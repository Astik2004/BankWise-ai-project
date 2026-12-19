package com.bankwise.modules.document.dto;

import com.bankwise.modules.document.domain.DocumentStatus;
import lombok.Builder;

@Builder
public record DocumentUploadResponse(
        String id,
        String title,
        DocumentStatus status
) {
}