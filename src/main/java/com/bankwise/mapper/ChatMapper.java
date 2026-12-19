package com.bankwise.mapper;

import com.bankwise.entity.ChatMessage;
import com.bankwise.dto.response.ChatResponse;
import com.bankwise.entity.RagResult;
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