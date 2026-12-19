package com.bankwise.unit.controller;

import com.bankwise.controller.ConversationController;
import com.bankwise.dto.request.CreateConversationRequest;
import com.bankwise.dto.response.ApiResponse;
import com.bankwise.dto.response.ConversationResponse;
import com.bankwise.entity.ChatMessage;
import com.bankwise.entity.Conversation;
import com.bankwise.entity.ConversationStatus;
import com.bankwise.mapper.ConversationMapper;
import com.bankwise.repository.ChatMessageRepository;
import com.bankwise.security.CustomUserDetails;
import com.bankwise.service.ConversationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationControllerTest {

    @Mock
    private ConversationService conversationService;

    @Mock
    private ConversationMapper conversationMapper;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private CustomUserDetails principal;

    @InjectMocks
    private ConversationController conversationController;

    @Test
    void testCreateConversationReturnsCreated() {
        UUID userId = UUID.randomUUID();
        UUID convId = UUID.randomUUID();
        CreateConversationRequest request = new CreateConversationRequest("RBI Policy");
        Conversation conv = Conversation.builder().userId(userId).title("RBI Policy").build();
        ConversationResponse dto = new ConversationResponse(
                convId, "RBI Policy", ConversationStatus.ACTIVE, Instant.now(), Instant.now(), 0);

        when(principal.getUserId()).thenReturn(userId);
        when(conversationService.create(userId, "RBI Policy")).thenReturn(conv);
        when(conversationMapper.toResponse(conv)).thenReturn(dto);

        ResponseEntity<ApiResponse<ConversationResponse>> response = conversationController.create(request, principal);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(dto, response.getBody().getData());
    }

    @Test
    void testGetAllAndGetByIdAndArchive() {
        UUID userId = UUID.randomUUID();
        UUID convId = UUID.randomUUID();
        Conversation conv = Conversation.builder().userId(userId).title("Chat").build();
        ConversationResponse dto = new ConversationResponse(
                convId, "Chat", ConversationStatus.ACTIVE, Instant.now(), Instant.now(), 0);

        when(principal.getUserId()).thenReturn(userId);
        when(conversationService.getActiveConversations(userId)).thenReturn(List.of(conv));
        when(conversationService.getOwnedConversation(convId, userId)).thenReturn(conv);
        when(conversationMapper.toResponse(conv)).thenReturn(dto);

        assertEquals(1, conversationController.getAll(principal).getBody().getData().size());
        assertEquals(dto, conversationController.getById(convId, principal).getBody().getData());
        assertEquals(HttpStatus.NO_CONTENT, conversationController.archive(convId, principal).getStatusCode());
        verify(conversationService).archive(convId, userId);
    }

    @Test
    void testGetMessagesValidatesOwnershipAndReturnsMessages() {
        UUID userId = UUID.randomUUID();
        UUID convId = UUID.randomUUID();
        List<ChatMessage> messages = List.of(ChatMessage.builder().content("hello").build());

        when(principal.getUserId()).thenReturn(userId);
        when(conversationService.getOwnedConversation(convId, userId)).thenReturn(Conversation.builder().build());
        when(chatMessageRepository.findAllByConversationIdAndUserIdOrderByCreatedAtAsc(convId, userId))
                .thenReturn(messages);

        ResponseEntity<ApiResponse<List<ChatMessage>>> response =
                conversationController.getMessages(convId, principal);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(messages, response.getBody().getData());
        verify(conversationService).getOwnedConversation(convId, userId);
    }
}
