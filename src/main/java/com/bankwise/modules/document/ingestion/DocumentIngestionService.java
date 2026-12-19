package com.bankwise.modules.document.ingestion;

import com.bankwise.modules.document.ingestion.model.IngestedDocument;

import java.util.UUID;

public interface DocumentIngestionService {

    IngestedDocument ingest(UUID documentId);
}