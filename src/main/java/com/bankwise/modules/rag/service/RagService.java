package com.bankwise.modules.rag.service;

import com.bankwise.modules.rag.domain.RagQuery;
import com.bankwise.modules.rag.domain.RagResult;

public interface RagService {

    RagResult answer(RagQuery query);
}