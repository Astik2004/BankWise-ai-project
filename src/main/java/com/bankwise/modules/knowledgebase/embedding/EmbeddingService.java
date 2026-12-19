package com.bankwise.modules.knowledgebase.embedding;

import com.bankwise.modules.knowledgebase.domain.KnowledgeBaseChunk;

import java.util.List;
import java.util.UUID;

public interface EmbeddingService {

    void embed(List<KnowledgeBaseChunk> chunks);

    void deleteByChunkIds(List<UUID> chunkIds);
}