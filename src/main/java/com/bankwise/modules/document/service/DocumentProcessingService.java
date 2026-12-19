package com.bankwise.modules.document.service;

import java.util.UUID;

public interface DocumentProcessingService {

    void process(UUID documentId);
}