package com.bankwise.mapper;

import com.bankwise.entity.Conversation;
import com.bankwise.dto.response.ConversationResponse;
import org.springframework.stereotype.Component;

@Component
public class ConversationMapper {

    public ConversationResponse toResponse(Conversation conversation) {
        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getStatus(),
                conversation.getCreatedAt(),
                conversation.getLastMessageAt(),
                conversation.getMessageCount()
        );
    }
}