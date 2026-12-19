package com.bankwise.modules.knowledgebase.service;

import com.bankwise.modules.knowledgebase.domain.KnowledgeBase;

import java.util.UUID;

public interface KnowledgeBaseService {

    KnowledgeBase getOrCreateDefault(UUID ownerId);

    KnowledgeBase getById(UUID knowledgeBaseId, UUID ownerId);

    KnowledgeBase getById(UUID knowledgeBaseId);
}
