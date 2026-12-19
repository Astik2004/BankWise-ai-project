package com.bankwise.controller;

import com.bankwise.entity.ChatMessage;
import com.bankwise.repository.ChatMessageRepository;
import com.bankwise.dto.response.ApiResponse;
import com.bankwise.entity.Conversation;
import com.bankwise.dto.response.ConversationResponse;
import com.bankwise.dto.request.CreateConversationRequest;
import com.bankwise.mapper.ConversationMapper;
import com.bankwise.service.ConversationService;
import com.bankwise.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    private final ConversationMapper conversationMapper;
    private final ChatMessageRepository chatMessageRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<ConversationResponse>> create(
            @Valid @RequestBody CreateConversationRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Conversation conversation = conversationService.create(principal.getUserId(), request.title());

        ConversationResponse response = conversationMapper.toResponse(conversation);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(
                                "Conversation created successfully",
                                response
                        )
                );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getAll(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        List<ConversationResponse> conversations =
                conversationService
                        .getActiveConversations(principal.getUserId())
                        .stream()
                        .map(conversationMapper::toResponse)
                        .toList();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Conversations fetched successfully",
                        conversations
                )
        );
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<ApiResponse<ConversationResponse>> getById(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        Conversation conversation = conversationService.getOwnedConversation(
                        conversationId,
                        principal.getUserId());

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Conversation fetched successfully",
                        conversationMapper.toResponse(conversation)
                )
        );
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getMessages(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        // Validate ownership first
        conversationService.getOwnedConversation(conversationId, principal.getUserId());

        List<ChatMessage> messages = chatMessageRepository.findAllByConversationIdAndUserIdOrderByCreatedAtAsc(
                conversationId,
                principal.getUserId()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Messages fetched successfully",
                        messages
                )
        );
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> archive(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        conversationService.archive(conversationId, principal.getUserId());

        return ResponseEntity.noContent().build();
    }
}
