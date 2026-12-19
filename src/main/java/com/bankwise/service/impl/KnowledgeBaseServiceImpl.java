package com.bankwise.service.impl;

import com.bankwise.service.KnowledgeBaseService;

import com.bankwise.exception.ResourceNotFoundException;
import com.bankwise.entity.KnowledgeBase;
import com.bankwise.entity.KnowledgeBaseStatus;
import com.bankwise.repository.KnowledgeBaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private static final String DEFAULT_NAME = "My Knowledge Base";

    private static final String DEFAULT_DESCRIPTION = "Default knowledge base for uploaded documents";

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    @Override
    public KnowledgeBase getOrCreateDefault(UUID ownerId) {
        return knowledgeBaseRepository
                .findByOwnerIdAndDefaultKnowledgeBaseTrue(ownerId)
                .orElseGet(() -> createDefault(ownerId));
    }

    @Override
    public KnowledgeBase getById(UUID knowledgeBaseId, UUID ownerId) {
        return knowledgeBaseRepository
                .findByIdAndOwnerId(knowledgeBaseId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Knowledge base not found"
                        )
                );
    }

    @Override
    public KnowledgeBase getById(UUID knowledgeBaseId) {
        return knowledgeBaseRepository
                .findById(knowledgeBaseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Knowledge base not found: " + knowledgeBaseId
                        )
                );
    }

    private KnowledgeBase createDefault(UUID ownerId) {
        KnowledgeBase knowledgeBase = KnowledgeBase.builder()
                .ownerId(ownerId)
                .name(DEFAULT_NAME)
                .description(DEFAULT_DESCRIPTION)
                .status(KnowledgeBaseStatus.ACTIVE)
                .defaultKnowledgeBase(true)
                .build();

        return knowledgeBaseRepository.save(knowledgeBase);
    }
}
