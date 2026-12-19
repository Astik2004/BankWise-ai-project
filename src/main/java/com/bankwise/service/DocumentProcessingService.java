package com.bankwise.service;

import java.util.UUID;

public interface DocumentProcessingService {

    void process(UUID documentId);
}