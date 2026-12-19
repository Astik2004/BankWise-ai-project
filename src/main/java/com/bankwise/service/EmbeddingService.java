package com.bankwise.service;

import com.bankwise.entity.KnowledgeBaseChunk;

import java.util.List;
import java.util.UUID;

public interface EmbeddingService {

    void embed(List<KnowledgeBaseChunk> chunks);

    void deleteByChunkIds(List<UUID> chunkIds);
}