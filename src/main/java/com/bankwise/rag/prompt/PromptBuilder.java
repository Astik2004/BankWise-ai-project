package com.bankwise.rag.prompt;

import com.bankwise.entity.RagPrompt;
import com.bankwise.entity.RagQuery;

public interface PromptBuilder {

    RagPrompt build(RagQuery query, String context);
}