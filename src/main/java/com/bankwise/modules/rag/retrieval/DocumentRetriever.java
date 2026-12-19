package com.bankwise.modules.rag.retrieval;

import com.bankwise.modules.rag.domain.RagQuery;
import com.bankwise.modules.rag.domain.RetrievedDocument;

import java.util.List;

public interface DocumentRetriever {

    List<RetrievedDocument> retrieve(RagQuery query);
}