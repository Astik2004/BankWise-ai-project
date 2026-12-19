package com.bankwise.rag.query;

import com.bankwise.entity.RagQuery;

public interface QueryProcessor {

    RagQuery process(RagQuery query);
}