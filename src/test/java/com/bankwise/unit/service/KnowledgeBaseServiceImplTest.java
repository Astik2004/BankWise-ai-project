package com.bankwise.unit.service;

import com.bankwise.entity.KnowledgeBase;
import com.bankwise.entity.KnowledgeBaseStatus;
import com.bankwise.exception.ResourceNotFoundException;
import com.bankwise.repository.KnowledgeBaseRepository;
import com.bankwise.service.impl.KnowledgeBaseServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KnowledgeBaseServiceImplTest {

    @Mock
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @InjectMocks
    private KnowledgeBaseServiceImpl knowledgeBaseService;

    @Test
    void testGetOrCreateDefaultReturnsExisting() {
        UUID ownerId = UUID.randomUUID();
        KnowledgeBase existing = KnowledgeBase.builder().ownerId(ownerId).defaultKnowledgeBase(true).build();
        when(knowledgeBaseRepository.findByOwnerIdAndDefaultKnowledgeBaseTrue(ownerId))
                .thenReturn(Optional.of(existing));

        KnowledgeBase result = knowledgeBaseService.getOrCreateDefault(ownerId);

        assertSame(existing, result);
        verify(knowledgeBaseRepository, never()).save(any());
    }

    @Test
    void testGetOrCreateDefaultCreatesWhenMissing() {
        UUID ownerId = UUID.randomUUID();
        when(knowledgeBaseRepository.findByOwnerIdAndDefaultKnowledgeBaseTrue(ownerId))
                .thenReturn(Optional.empty());
        when(knowledgeBaseRepository.save(any(KnowledgeBase.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        KnowledgeBase result = knowledgeBaseService.getOrCreateDefault(ownerId);

        assertEquals(ownerId, result.getOwnerId());
        assertEquals("My Knowledge Base", result.getName());
        assertEquals(KnowledgeBaseStatus.ACTIVE, result.getStatus());
        assertTrue(result.isDefaultKnowledgeBase());
    }

    @Test
    void testGetByIdAndOwnerFoundAndMissing() {
        UUID kbId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        KnowledgeBase kb = KnowledgeBase.builder().ownerId(ownerId).build();

        when(knowledgeBaseRepository.findByIdAndOwnerId(kbId, ownerId)).thenReturn(Optional.of(kb));
        assertSame(kb, knowledgeBaseService.getById(kbId, ownerId));

        when(knowledgeBaseRepository.findByIdAndOwnerId(kbId, ownerId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> knowledgeBaseService.getById(kbId, ownerId));
    }

    @Test
    void testGetByIdFoundAndMissing() {
        UUID kbId = UUID.randomUUID();
        KnowledgeBase kb = KnowledgeBase.builder().build();

        when(knowledgeBaseRepository.findById(kbId)).thenReturn(Optional.of(kb));
        assertSame(kb, knowledgeBaseService.getById(kbId));

        when(knowledgeBaseRepository.findById(kbId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> knowledgeBaseService.getById(kbId));
    }
}
