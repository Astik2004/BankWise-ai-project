package com.bankwise.rag.validation;

import com.bankwise.entity.RetrievedDocument;

import java.util.List;

public interface AnswerValidator {

    void validate(String answer, List<RetrievedDocument> retrievedDocuments);
}