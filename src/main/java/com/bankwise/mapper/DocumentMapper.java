package com.bankwise.mapper;

import com.bankwise.entity.Document;
import com.bankwise.dto.response.DocumentResponse;
import com.bankwise.dto.response.DocumentUploadResponse;

public interface DocumentMapper {

    DocumentResponse toResponse(Document document);

    DocumentUploadResponse toUploadResponse(Document document);
}