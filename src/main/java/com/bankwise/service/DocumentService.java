package com.bankwise.service;

import com.bankwise.dto.response.DocumentResponse;
import com.bankwise.dto.response.DocumentUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

public interface DocumentService {

    DocumentUploadResponse upload(MultipartFile file, String title, UUID ownerId);

    DocumentResponse getById(UUID documentId, UUID ownerId);

    List<DocumentResponse> getAll(UUID ownerId);

    InputStream getContent(UUID documentId, UUID ownerId);

    void delete(UUID documentId, UUID ownerId);
}
