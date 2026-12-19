package com.bankwise.modules.rag.context;

import com.bankwise.modules.rag.domain.RetrievedDocument;

import java.util.List;

public interface ContextBuilder {

    String build(List<RetrievedDocument> documents);
}