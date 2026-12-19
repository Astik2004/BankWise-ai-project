package com.bankwise.service;

import com.bankwise.entity.IngestedDocument;

public interface KnowledgeBaseIngestion {

    void ingest(IngestedDocument document);
}