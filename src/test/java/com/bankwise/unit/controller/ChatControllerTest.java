package com.bankwise.unit.controller;

import com.bankwise.controller.ChatController;
import com.bankwise.dto.request.ChatRequest;
import com.bankwise.dto.response.ApiResponse;
import com.bankwise.dto.response.ChatResponse;
import com.bankwise.entity.ChatMessage;
import com.bankwise.security.CustomUserDetails;
import com.bankwise.service.ChatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatService chatService;

    @Mock
    private CustomUserDetails principal;

    @InjectMocks
    private ChatController chatController;

    @Test
    void testChatReturnsOkWithResponse() {
        UUID userId = UUID.randomUUID();
        UUID convId = UUID.randomUUID();
        UUID msgId = UUID.randomUUID();
        ChatRequest request = new ChatRequest(convId, "What is repo rate?");
        ChatResponse expected = new ChatResponse(convId, msgId, "6.5%", List.of());

        when(principal.getUserId()).thenReturn(userId);
        when(chatService.chat(request, userId)).thenReturn(expected);

        ResponseEntity<ApiResponse<ChatResponse>> response = chatController.chat(request, principal);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody().getData());
        verify(chatService).chat(request, userId);
    }

    @Test
    void testGetMessagesReturnsConversationMessages() {
        UUID userId = UUID.randomUUID();
        UUID convId = UUID.randomUUID();
        List<ChatMessage> messages = List.of(ChatMessage.builder().content("hi").build());

        when(principal.getUserId()).thenReturn(userId);
        when(chatService.getMessages(convId, userId)).thenReturn(messages);

        ResponseEntity<ApiResponse<List<ChatMessage>>> response = chatController.getMessages(convId, principal);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(messages, response.getBody().getData());
        verify(chatService).getMessages(convId, userId);
    }
}
