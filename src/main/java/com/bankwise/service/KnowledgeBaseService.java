package com.bankwise.service;

import com.bankwise.entity.KnowledgeBase;

import java.util.UUID;

public interface KnowledgeBaseService {

    KnowledgeBase getOrCreateDefault(UUID ownerId);

    KnowledgeBase getById(UUID knowledgeBaseId, UUID ownerId);

    KnowledgeBase getById(UUID knowledgeBaseId);
}
