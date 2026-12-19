package com.bankwise.modules.rag.prompt;

import com.bankwise.modules.rag.domain.RagPrompt;
import com.bankwise.modules.rag.domain.RagQuery;

public interface PromptBuilder {

    RagPrompt build(RagQuery query, String context);
}