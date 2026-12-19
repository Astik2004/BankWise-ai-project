package com.bankwise.modules.rag.domain;

public record RagPrompt(
        String systemInstruction,
        String userInstruction
) { }