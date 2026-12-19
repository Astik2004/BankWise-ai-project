package com.bankwise.entity;

import java.util.UUID;

public record Citation(
        UUID documentId,
        UUID chunkId,
        int chunkIndex,
        Double score
) {}