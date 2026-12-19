package com.bankwise.event;

import java.util.UUID;

public record DocumentProcessingEvent(UUID documentId) {
}