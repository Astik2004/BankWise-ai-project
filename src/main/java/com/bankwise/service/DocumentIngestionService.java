package com.bankwise.service;

import com.bankwise.entity.IngestedDocument;

import java.util.UUID;

public interface DocumentIngestionService {

    IngestedDocument ingest(UUID documentId);
}