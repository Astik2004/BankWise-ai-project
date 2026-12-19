package com.bankwise.modules.chat.service;

import com.bankwise.modules.chat.domain.ChatMessage;
import com.bankwise.modules.chat.dto.ChatRequest;
import com.bankwise.modules.chat.dto.ChatResponse;

import java.util.List;
import java.util.UUID;

public interface ChatService {
    ChatResponse chat(ChatRequest request, UUID userId);
    List<ChatMessage> getMessages(UUID conversationId, UUID userId);
}
