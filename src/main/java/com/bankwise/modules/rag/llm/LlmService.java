package com.bankwise.modules.rag.llm;

import com.bankwise.modules.rag.domain.RagPrompt;

public interface LlmService {

    String generate(RagPrompt prompt);
}