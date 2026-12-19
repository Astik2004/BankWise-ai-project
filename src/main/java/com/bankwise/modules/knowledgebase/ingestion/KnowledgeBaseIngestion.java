package com.bankwise.modules.knowledgebase.ingestion;

import com.bankwise.modules.document.ingestion.model.IngestedDocument;

public interface KnowledgeBaseIngestion {

    void ingest(IngestedDocument document);
}