package com.bankwise.modules.rag.citation;

import com.bankwise.modules.rag.domain.RetrievedDocument;

import java.util.List;

public interface CitationBuilder {

    List<Citation> build(List<RetrievedDocument> documents);
}