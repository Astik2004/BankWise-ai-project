package com.bankwise.service;

import com.bankwise.entity.ChatMessage;
import com.bankwise.dto.request.ChatRequest;
import com.bankwise.dto.response.ChatResponse;

import java.util.List;
import java.util.UUID;

public interface ChatService {
    ChatResponse chat(ChatRequest request, UUID userId);
    List<ChatMessage> getMessages(UUID conversationId, UUID userId);
}
