
package com.shopsphere.auth.service;

import com.shopsphere.auth.entity.RefreshToken;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.exception.RefreshTokenException;
import com.shopsphere.auth.repository.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private RefreshTokenFamilyService refreshTokenFamilyService;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    @Test
    void shouldCreateRefreshTokenSuccessfully() throws Exception {

        User user = new User();
        UUID familyId = UUID.randomUUID();

        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String rawToken = refreshTokenService.createRefreshToken(user, familyId);

        assertNotNull(rawToken);
        assertFalse(rawToken.isBlank());

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        assertEquals(hashToken(rawToken), savedToken.getTokenHash());
        assertNotEquals(rawToken, savedToken.getTokenHash());
        assertEquals(user, savedToken.getUser());
        assertEquals(familyId, savedToken.getFamilyId());
        assertFalse(savedToken.isRevoked());
        assertTrue(savedToken.getExpiryDate().isAfter(Instant.now()));
    }

    @Test
    void shouldValidateActiveRefreshToken() throws Exception {

        String rawToken = "valid-refresh-token";

        RefreshToken token = new RefreshToken();
        token.setTokenHash(hashToken(rawToken));
        token.setExpiryDate(Instant.now().plusSeconds(3600));
        token.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        RefreshToken result =
                refreshTokenService.validateRefreshToken(rawToken);

        assertSame(token, result);

        verify(refreshTokenRepository).findByTokenHash(hashToken(rawToken));
        verifyNoInteractions(refreshTokenFamilyService);
    }

    @Test
    void shouldRejectEmptyRefreshToken() {

        assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.validateRefreshToken(null)
        );

        assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.validateRefreshToken(" ")
        );

        verifyNoInteractions(
                refreshTokenRepository,
                refreshTokenFamilyService
        );
    }

    @Test
    void shouldRejectUnknownRefreshToken() throws Exception {

        String rawToken = "unknown-token";

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.empty());

        assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.validateRefreshToken(rawToken)
        );
    }

    @Test
    void shouldRejectExpiredRefreshToken() throws Exception {

        String rawToken = "expired-token";

        RefreshToken token = new RefreshToken();
        token.setExpiryDate(Instant.now().minusSeconds(60));
        token.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.validateRefreshToken(rawToken)
        );

        verifyNoInteractions(refreshTokenFamilyService);
    }

    @Test
    void shouldRevokeFamilyWhenRevokedTokenIsReused() throws Exception {

        String rawToken = "reused-token";
        UUID familyId = UUID.randomUUID();

        RefreshToken token = new RefreshToken();
        token.setFamilyId(familyId);
        token.setRevoked(true);

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.validateRefreshToken(rawToken)
        );

        verify(refreshTokenFamilyService).revokeFamily(familyId);
    }

    @Test
    void shouldRevokeRefreshTokenSuccessfully() throws Exception {

        String rawToken = "token-to-revoke";

        RefreshToken token = new RefreshToken();
        token.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.of(token));

        refreshTokenService.revokeRefreshToken(rawToken);

        assertTrue(token.isRevoked());

        verify(refreshTokenRepository).save(token);
    }

    @Test
    void shouldIgnoreUnknownTokenDuringRevocation() throws Exception {

        String rawToken = "unknown-token";

        when(refreshTokenRepository.findByTokenHash(hashToken(rawToken)))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(
                () -> refreshTokenService.revokeRefreshToken(rawToken)
        );

        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    private String hashToken(String token) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hashedBytes = digest.digest(
                token.getBytes(StandardCharsets.UTF_8)
        );

        return Base64.getEncoder().encodeToString(hashedBytes);
    }
}
