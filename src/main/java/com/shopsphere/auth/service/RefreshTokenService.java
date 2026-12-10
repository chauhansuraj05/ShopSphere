
package com.shopsphere.auth.service;

import com.shopsphere.auth.entity.RefreshToken;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.repository.RefreshTokenRepository;
import com.shopsphere.auth.exception.RefreshTokenException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private final RefreshTokenFamilyService refreshTokenFamilyService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // Creates a new refresh-token family for a fresh login
    public String createRefreshToken(User user) {
        return createRefreshToken(user, UUID.randomUUID());
    }

    // Creates a refresh token using an existing family ID during rotation
    public String createRefreshToken(User user, UUID familyId) {

        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(604800));
        refreshToken.setRevoked(false);
        refreshToken.setFamilyId(familyId);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }


    public RefreshToken validateRefreshToken(String rawToken) {

        // Reject null or empty refresh tokens
        if (rawToken == null || rawToken.isBlank()) {
            throw new RefreshTokenException(
                    "Refresh token cannot be empty"
            );
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new RefreshTokenException("Refresh token not found")
                );

        // Detect reuse of an already-revoked token
        if (refreshToken.isRevoked()) {

            refreshTokenFamilyService.revokeFamily(
                    refreshToken.getFamilyId()
            );

            throw new RefreshTokenException(
                    "Refresh token reuse detected. Please login again."
            );
        }

        // Check token expiry
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new RefreshTokenException(
                    "Refresh token has expired"
            );
        }

        return refreshToken;
    }

    // Converts the raw refresh token into a SHA-256 hash
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm not available", exception
            );
        }
    }

    // Revokes a refresh token
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(refreshToken -> {
                    refreshToken.setRevoked(true);
                    refreshTokenRepository.save(refreshToken);
                });
    }
}
