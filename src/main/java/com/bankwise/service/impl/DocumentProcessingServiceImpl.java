package com.bankwise.service.impl;

import com.bankwise.service.DocumentProcessingService;

import com.bankwise.entity.Document;
import com.bankwise.entity.DocumentStatus;
import com.bankwise.service.DocumentIngestionService;
import com.bankwise.entity.IngestedDocument;
import com.bankwise.repository.DocumentRepository;
import com.bankwise.service.KnowledgeBaseIngestion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentProcessingServiceImpl implements DocumentProcessingService {

    private final DocumentRepository documentRepository;
    private final DocumentIngestionService documentIngestionService;
    private final KnowledgeBaseIngestion knowledgeBaseIngestion;

    @Override
    public void process(UUID documentId) {
        Document document =
                documentRepository.findById(documentId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Document not found"
                                )
                        );

        markProcessing(document);

        try {
            IngestedDocument ingestedDocument = documentIngestionService.ingest(documentId);

            knowledgeBaseIngestion.ingest(ingestedDocument);

            markProcessed(document);

        } catch (RuntimeException exception) {
            markFailed(document, exception);
            throw exception;
        }
    }

    private void markProcessing(Document document) {
        document.setStatus(DocumentStatus.PROCESSING);
        document.setFailureReason(null);
        documentRepository.save(document);
    }

    private void markProcessed(Document document) {
        document.setStatus(DocumentStatus.PROCESSED);
        document.setFailureReason(null);
        documentRepository.save(document);
    }

    private void markFailed(
            Document document,
            RuntimeException exception
    ) {
        document.setStatus(DocumentStatus.FAILED);
        document.setFailureReason(exception.getMessage());
        documentRepository.save(document);
    }
}