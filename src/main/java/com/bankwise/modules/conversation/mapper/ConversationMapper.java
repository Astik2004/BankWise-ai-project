package com.bankwise.modules.conversation.mapper;

import com.bankwise.modules.conversation.domain.Conversation;
import com.bankwise.modules.conversation.dto.ConversationResponse;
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