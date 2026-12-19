package com.bankwise.unit.service;

import com.bankwise.entity.Conversation;
import com.bankwise.entity.ConversationStatus;
import com.bankwise.exception.ResourceNotFoundException;
import com.bankwise.repository.ConversationRepository;
import com.bankwise.service.impl.ConversationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationServiceImplTest {

    @Mock
    private ConversationRepository conversationRepository;

    @InjectMocks
    private ConversationServiceImpl conversationService;

    @Test
    void testCreateUsesDefaultTitleWhenBlank() {
        UUID userId = UUID.randomUUID();
        when(conversationRepository.save(any(Conversation.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Conversation result = conversationService.create(userId, "   ");

        assertEquals(userId, result.getUserId());
        assertEquals("New Conversation", result.getTitle());
        assertEquals(ConversationStatus.ACTIVE, result.getStatus());
        assertEquals(0, result.getMessageCount());
    }

    @Test
    void testCreateTrimsProvidedTitle() {
        UUID userId = UUID.randomUUID();
        when(conversationRepository.save(any(Conversation.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Conversation result = conversationService.create(userId, "  Loan Rates  ");

        assertEquals("Loan Rates", result.getTitle());
    }

    @Test
    void testGetOwnedConversationFoundAndMissing() {
        UUID convId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Conversation conv = Conversation.builder().userId(userId).title("Chat").build();

        when(conversationRepository.findByIdAndUserId(convId, userId)).thenReturn(Optional.of(conv));
        assertSame(conv, conversationService.getOwnedConversation(convId, userId));

        when(conversationRepository.findByIdAndUserId(convId, userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> conversationService.getOwnedConversation(convId, userId));
    }

    @Test
    void testGetActiveConversations() {
        UUID userId = UUID.randomUUID();
        List<Conversation> expected = List.of(Conversation.builder().userId(userId).build());
        when(conversationRepository.findAllByUserIdAndStatusOrderByLastMessageAtDesc(
                userId, ConversationStatus.ACTIVE)).thenReturn(expected);

        assertEquals(expected, conversationService.getActiveConversations(userId));
    }

    @Test
    void testArchiveUpdatesStatusAndSaves() {
        UUID convId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Conversation conv = Conversation.builder()
                .userId(userId)
                .status(ConversationStatus.ACTIVE)
                .build();
        when(conversationRepository.findByIdAndUserId(convId, userId)).thenReturn(Optional.of(conv));

        conversationService.archive(convId, userId);

        assertEquals(ConversationStatus.ARCHIVED, conv.getStatus());
        verify(conversationRepository).save(conv);
    }

    @Test
    void testUpdateAfterMessagesIncrementsAndSaves() {
        Conversation conv = Conversation.builder().messageCount(1).build();

        conversationService.updateAfterMessages(conv, 2);

        assertEquals(3, conv.getMessageCount());
        verify(conversationRepository).save(conv);
    }
}
