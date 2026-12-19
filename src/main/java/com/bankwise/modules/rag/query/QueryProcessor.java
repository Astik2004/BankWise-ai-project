package com.bankwise.modules.rag.query;

import com.bankwise.modules.rag.domain.RagQuery;

public interface QueryProcessor {

    RagQuery process(RagQuery query);
}