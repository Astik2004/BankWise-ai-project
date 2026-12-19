package com.bankwise.modules.chat.controller;

import com.bankwise.modules.chat.domain.ChatMessage;
import com.bankwise.modules.chat.dto.ChatRequest;
import com.bankwise.modules.chat.dto.ChatResponse;
import com.bankwise.modules.chat.service.ChatService;
import com.bankwise.common.response.ApiResponse;
import com.bankwise.security.principal.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {

        log.info("Received chat request from user {}", principal.getUserId());

        ChatResponse response = chatService.chat(request, principal.getUserId());

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Chat response generated successfully",
                        response
                )
        );
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getMessages(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        log.info("Fetching messages for conversation {} from user {}", conversationId, principal.getUserId());
        List<ChatMessage> messages = chatService.getMessages(conversationId, principal.getUserId());
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Messages fetched successfully",
                        messages
                )
        );
    }
}
