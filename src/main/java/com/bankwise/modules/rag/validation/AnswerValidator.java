package com.bankwise.modules.rag.validation;

import com.bankwise.modules.rag.domain.RetrievedDocument;

import java.util.List;

public interface AnswerValidator {

    void validate(String answer, List<RetrievedDocument> retrievedDocuments);
}