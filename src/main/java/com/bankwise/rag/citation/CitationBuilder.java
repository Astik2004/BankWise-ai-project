package com.bankwise.rag.citation;

import com.bankwise.entity.Citation;

import com.bankwise.entity.RetrievedDocument;

import java.util.List;

public interface CitationBuilder {

    List<Citation> build(List<RetrievedDocument> documents);
}