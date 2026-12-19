package com.bankwise.modules.document.event;

import java.util.UUID;

public record DocumentProcessingEvent(UUID documentId) {
}