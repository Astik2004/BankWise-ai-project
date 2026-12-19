package com.bankwise.unit.service;

import com.bankwise.entity.RevokedToken;
import com.bankwise.repository.RevokedTokenRepository;
import com.bankwise.service.impl.TokenRevocationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenRevocationServiceImplTest {

    @Mock
    private RevokedTokenRepository revokedTokenRepository;

    @InjectMocks
    private TokenRevocationServiceImpl tokenRevocationService;

    @Test
    void testRevokeSavesTokenWhenValidAndNotAlreadyRevoked() {
        String tokenId = "jti-123";
        Instant expiresAt = Instant.now().plusSeconds(3600);
        when(revokedTokenRepository.existsByTokenId(tokenId)).thenReturn(false);

        tokenRevocationService.revoke(tokenId, expiresAt);

        ArgumentCaptor<RevokedToken> captor = ArgumentCaptor.forClass(RevokedToken.class);
        verify(revokedTokenRepository).save(captor.capture());
        assertEquals(tokenId, captor.getValue().getTokenId());
        assertEquals(expiresAt, captor.getValue().getExpiresAt());
        assertNotNull(captor.getValue().getRevokedAt());
    }

    @Test
    void testRevokeSkipsSaveWhenAlreadyRevoked() {
        when(revokedTokenRepository.existsByTokenId("jti-dup")).thenReturn(true);

        tokenRevocationService.revoke("jti-dup", Instant.now().plusSeconds(600));

        verify(revokedTokenRepository, never()).save(any());
    }

    @Test
    void testRevokeIgnoresDuplicateKeyException() {
        when(revokedTokenRepository.existsByTokenId("jti-race")).thenReturn(false);
        when(revokedTokenRepository.save(any(RevokedToken.class)))
                .thenThrow(new DuplicateKeyException("duplicate"));

        assertDoesNotThrow(() ->
                tokenRevocationService.revoke("jti-race", Instant.now().plusSeconds(600)));
    }

    @Test
    void testRevokeRejectsBlankTokenIdNullOrPastExpiration() {
        Instant future = Instant.now().plusSeconds(600);
        assertThrows(IllegalArgumentException.class, () -> tokenRevocationService.revoke("  ", future));
        assertThrows(IllegalArgumentException.class, () -> tokenRevocationService.revoke("jti-1", null));
        assertThrows(IllegalArgumentException.class,
                () -> tokenRevocationService.revoke("jti-1", Instant.now().minusSeconds(10)));
    }

    @Test
    void testIsRevokedHandlesBlankAndDelegatesToRepository() {
        assertFalse(tokenRevocationService.isRevoked(null));
        assertFalse(tokenRevocationService.isRevoked(""));
        verifyNoInteractions(revokedTokenRepository);

        when(revokedTokenRepository.existsByTokenId("jti-1")).thenReturn(true);
        assertTrue(tokenRevocationService.isRevoked("jti-1"));
    }
}
