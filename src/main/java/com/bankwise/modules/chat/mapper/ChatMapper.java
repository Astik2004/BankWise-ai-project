package com.bankwise.modules.chat.mapper;

import com.bankwise.modules.chat.domain.ChatMessage;
import com.bankwise.modules.chat.dto.ChatResponse;
import com.bankwise.modules.rag.domain.RagResult;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {

    public ChatResponse toResponse(
            ChatMessage assistantMessage,
            RagResult ragResult
    ) {
        return new ChatResponse(
                assistantMessage.getConversationId(),
                assistantMessage.getId(),
                ragResult.answer(),
                ragResult.citations()
        );
    }
}