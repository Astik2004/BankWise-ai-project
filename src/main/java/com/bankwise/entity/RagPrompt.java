package com.bankwise.entity;

public record RagPrompt(
        String systemInstruction,
        String userInstruction
) { }