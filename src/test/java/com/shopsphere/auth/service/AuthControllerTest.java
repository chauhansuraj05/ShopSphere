package com.shopsphere.auth.service;

import com.shopsphere.auth.controller.AuthController;
import com.shopsphere.auth.dto.*;
import com.shopsphere.auth.service.AuthService;
import com.shopsphere.auth.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.security.core.Authentication;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthService authService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = mock(RegisterRequest.class);
        UserResponse expectedResponse = mock(UserResponse.class);

        when(userService.registerUser(request))
                .thenReturn(expectedResponse);

        UserResponse response = authController.register(request);

        assertSame(expectedResponse, response);
        verify(userService).registerUser(request);
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = mock(LoginRequest.class);
        LoginResponse expectedResponse = mock(LoginResponse.class);

        when(authService.login(request))
                .thenReturn(expectedResponse);

        LoginResponse response = authController.login(request);

        assertSame(expectedResponse, response);
        verify(authService).login(request);
    }

    @Test
    void shouldGetUserProfileSuccessfully() {

        when(authentication.getName()).thenReturn("suraj@example.com");

        String response = authController.getProfile(authentication);

        assertEquals(
                "Welcome to ShopSphere, suraj@example.com",
                response
        );
    }

    @Test
    void shouldRefreshTokenSuccessfully() {

        RefreshTokenRequest request = mock(RefreshTokenRequest.class);
        RefreshTokenResponse expectedResponse =
                mock(RefreshTokenResponse.class);

        when(authService.refreshToken(request))
                .thenReturn(expectedResponse);

        RefreshTokenResponse response =
                authController.refreshToken(request);

        assertSame(expectedResponse, response);
        verify(authService).refreshToken(request);
    }

    @Test
    void shouldLogoutSuccessfully() {

        RefreshTokenRequest request = mock(RefreshTokenRequest.class);

        String response = authController.logout(request);

        assertEquals("Logged out successfully", response);
        verify(authService).logout(request);
    }

    @Test
    void shouldChangePasswordSuccessfully() {

        ChangePasswordRequest request = mock(ChangePasswordRequest.class);

        when(authentication.getName()).thenReturn("suraj@example.com");

        String response = authController.changePassword(
                request,
                authentication
        );

        assertEquals("Password changed successfully", response);

        verify(userService).changePassword(
                "suraj@example.com",
                request
        );
    }

    @Test
    void shouldGetCurrentUserSuccessfully() {

        UserResponse expectedResponse = mock(UserResponse.class);

        when(authentication.getName()).thenReturn("suraj@example.com");

        when(userService.getCurrentUser("suraj@example.com"))
                .thenReturn(expectedResponse);

        UserResponse response =
                authController.getCurrentUser(authentication);

        assertSame(expectedResponse, response);

        verify(userService).getCurrentUser("suraj@example.com");
    }
}
