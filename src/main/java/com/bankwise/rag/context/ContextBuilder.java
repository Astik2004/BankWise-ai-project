package com.bankwise.rag.context;

import com.bankwise.entity.RetrievedDocument;

import java.util.List;

public interface ContextBuilder {

    String build(List<RetrievedDocument> documents);
}