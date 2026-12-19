package com.bankwise.service.impl;

import com.bankwise.service.ChatService;

import com.bankwise.entity.ChatMessage;
import com.bankwise.entity.ChatMessageRole;
import com.bankwise.dto.request.ChatRequest;
import com.bankwise.dto.response.ChatResponse;
import com.bankwise.mapper.ChatMapper;
import com.bankwise.repository.ChatMessageRepository;
import com.bankwise.entity.Conversation;
import com.bankwise.service.ConversationService;
import com.bankwise.entity.Document;
import com.bankwise.repository.DocumentRepository;
import com.bankwise.entity.KnowledgeBase;
import com.bankwise.service.KnowledgeBaseService;
import com.bankwise.entity.RagQuery;
import com.bankwise.entity.RagResult;
import com.bankwise.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final ConversationService conversationService;
    private final ChatMessageRepository chatMessageRepository;
    private final KnowledgeBaseService knowledgeBaseService;
    private final RagService ragService;
    private final ChatMapper chatMapper;
    private final DocumentRepository documentRepository;

    @Override
    public ChatResponse chat(ChatRequest request, UUID userId) {
        log.info("Processing chat request for user {}", userId);

        Conversation conversation = getOrCreateConversation(request, userId);

        log.debug("Using conversation {} for user {}", conversation.getId(), userId);

        RagResult ragResult = generateAnswer(request.message(), userId);

        ChatMessage userMessage = saveUserMessage(conversation.getId(), userId, request.message());

        log.debug("User message {} saved for conversation {}", userMessage.getId(), conversation.getId());

        ChatMessage assistantMessage = saveAssistantMessage(conversation.getId(), userId, ragResult.answer());

        conversationService.updateAfterMessages(conversation, 2);

        log.info("Chat request completed for conversation {}", conversation.getId());

        return chatMapper.toResponse(assistantMessage, ragResult);
    }

    @Override
    public List<ChatMessage> getMessages(UUID conversationId, UUID userId) {
        log.info("Fetching messages for conversation {} and user {}", conversationId, userId);
        return chatMessageRepository.findAllByConversationIdAndUserIdOrderByCreatedAtAsc(conversationId, userId);
    }

    private Conversation getOrCreateConversation(ChatRequest request, UUID userId) {

        if (request.conversationId() == null) {
            log.info("Creating new conversation for user {}", userId);
            return conversationService.create(userId, null);
        }

        return conversationService.getOwnedConversation(request.conversationId(), userId);
    }

    private ChatMessage saveUserMessage(UUID conversationId, UUID userId, String message) {

        ChatMessage userMessage = ChatMessage.builder()
                .conversationId(conversationId)
                .userId(userId)
                .role(ChatMessageRole.USER)
                .content(message.trim())
                .build();

        return chatMessageRepository.save(userMessage);
    }

    private RagResult generateAnswer(String message, UUID userId) {

        KnowledgeBase userKnowledgeBase = knowledgeBaseService.getOrCreateDefault(userId);
        UUID effectiveKbId = userKnowledgeBase.getId();
        UUID effectiveOwnerId = userId;

        // Check if the user has their own uploaded documents
        boolean userHasDocs = documentRepository.findAllByOwnerId(userId).stream()
                .anyMatch(doc -> doc.getKnowledgeBaseId() != null);

        if (!userHasDocs) {
            // Find bank's shared knowledge base from uploaded documents
            Optional<Document> anyBankDoc = documentRepository.findAll().stream()
                    .filter(doc -> doc.getKnowledgeBaseId() != null)
                    .findFirst();

            if (anyBankDoc.isPresent()) {
                effectiveKbId = anyBankDoc.get().getKnowledgeBaseId();
                effectiveOwnerId = anyBankDoc.get().getOwnerId();
                log.info("User {} has no documents; utilizing bank knowledge base {} (doc owner {})",
                        userId, effectiveKbId, effectiveOwnerId);
            }
        }

        log.debug("Using knowledge base {} for user {}", effectiveKbId, userId);

        RagQuery ragQuery = new RagQuery(message.trim(), effectiveOwnerId, effectiveKbId);

        return ragService.answer(ragQuery);
    }

    private ChatMessage saveAssistantMessage(UUID conversationId, UUID userId, String answer) {

        ChatMessage assistantMessage = ChatMessage.builder()
                .conversationId(conversationId)
                .userId(userId)
                .role(ChatMessageRole.ASSISTANT)
                .content(answer)
                .build();

        return chatMessageRepository.save(assistantMessage);
    }
}
