package com.bankwise.unit.mapper;

import com.bankwise.dto.response.ChatResponse;
import com.bankwise.entity.ChatMessage;
import com.bankwise.entity.RagResult;
import com.bankwise.entity.RagSource;
import com.bankwise.mapper.ChatMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ChatMapperTest {

    private final ChatMapper chatMapper = new ChatMapper();

    @Test
    void testToResponseMapsMessageAndRagResult() {
        UUID convId = UUID.randomUUID();
        UUID msgId = UUID.randomUUID();
        ChatMessage msg = ChatMessage.builder().conversationId(convId).build();
        msg.setId(msgId);
        RagResult ragResult = new RagResult("Answer text", List.of(), RagSource.INTERNAL_KNOWLEDGE_BASE);

        ChatResponse response = chatMapper.toResponse(msg, ragResult);

        assertEquals(convId, response.conversationId());
        assertEquals(msgId, response.messageId());
        assertEquals("Answer text", response.answer());
        assertEquals(List.of(), response.citations());
    }
}
