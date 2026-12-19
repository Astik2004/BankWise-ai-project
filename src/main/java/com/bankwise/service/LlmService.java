package com.bankwise.service;

import com.bankwise.entity.RagPrompt;

public interface LlmService {

    String generate(RagPrompt prompt);
}