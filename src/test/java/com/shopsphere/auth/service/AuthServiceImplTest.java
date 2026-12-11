
package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.LoginRequest;
import com.shopsphere.auth.dto.LoginResponse;
import com.shopsphere.auth.dto.RefreshTokenRequest;
import com.shopsphere.auth.dto.RefreshTokenResponse;
import com.shopsphere.auth.entity.RefreshToken;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.exception.RefreshTokenException;
import com.shopsphere.auth.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest();
        request.setEmail("suraj@example.com");
        request.setPassword("Password123");

        User user = new User();
        user.setEmail("suraj@example.com");

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("suraj@example.com");

        when(userRepository.findByEmail("suraj@example.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken("suraj@example.com"))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn("refresh-token");

        LoginResponse response = authService.login(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(refreshTokenService).createRefreshToken(user);
    }

    @Test
    void shouldRejectInvalidLoginCredentials() {

        LoginRequest request = new LoginRequest();
        request.setEmail("suraj@example.com");
        request.setPassword("WrongPassword");

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(
                new BadCredentialsException("Invalid credentials")
        );

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        verify(userRepository, never()).findByEmail(anyString());
        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void shouldRefreshTokensSuccessfully() {

        String oldRawToken = "old-refresh-token";
        UUID familyId = UUID.randomUUID();

        User user = new User();
        user.setEmail("suraj@example.com");

        RefreshToken oldToken = new RefreshToken();
        oldToken.setUser(user);
        oldToken.setFamilyId(familyId);

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken(oldRawToken);

        when(refreshTokenService.validateRefreshToken(oldRawToken))
                .thenReturn(oldToken);

        when(jwtService.generateToken("suraj@example.com"))
                .thenReturn("new-access-token");

        when(refreshTokenService.createRefreshToken(user, familyId))
                .thenReturn("new-refresh-token");

        RefreshTokenResponse response =
                authService.refreshToken(request);

        assertEquals("new-access-token", response.getAccessToken());
        assertEquals("new-refresh-token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());

        verify(refreshTokenService).revokeRefreshToken(oldRawToken);

        verify(refreshTokenService)
                .createRefreshToken(user, familyId);
    }

    @Test
    void shouldRejectRefreshTokenReuse() {

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("revoked-refresh-token");

        when(refreshTokenService.validateRefreshToken(
                "revoked-refresh-token"
        )).thenThrow(
                new RefreshTokenException("Refresh token reuse detected")
        );

        assertThrows(
                RefreshTokenException.class,
                () -> authService.refreshToken(request)
        );

        verify(refreshTokenService, never())
                .revokeRefreshToken(anyString());

        verifyNoInteractions(jwtService);
    }
}
