package com.bankwise.modules.document.mapper;

import com.bankwise.modules.document.domain.Document;
import com.bankwise.modules.document.dto.DocumentResponse;
import com.bankwise.modules.document.dto.DocumentUploadResponse;

public interface DocumentMapper {

    DocumentResponse toResponse(Document document);

    DocumentUploadResponse toUploadResponse(Document document);
}