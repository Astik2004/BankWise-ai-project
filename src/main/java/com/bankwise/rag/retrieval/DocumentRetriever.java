package com.bankwise.rag.retrieval;

import com.bankwise.entity.RagQuery;
import com.bankwise.entity.RetrievedDocument;

import java.util.List;

public interface DocumentRetriever {

    List<RetrievedDocument> retrieve(RagQuery query);
}