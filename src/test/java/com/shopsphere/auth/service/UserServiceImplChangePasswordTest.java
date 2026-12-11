
package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.ChangePasswordRequest;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplChangePasswordTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenFamilyService refreshTokenFamilyService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldChangePasswordSuccessfully() {

        User user = new User();
        user.setId(1L);
        user.setEmail("suraj@example.com");
        user.setPassword("old-encoded-password");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("OldPassword123");
        request.setNewPassword("NewPassword123");

        when(userRepository.findByEmail("suraj@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "OldPassword123",
                "old-encoded-password"
        )).thenReturn(true);

        when(passwordEncoder.matches(
                "NewPassword123",
                "old-encoded-password"
        )).thenReturn(false);

        when(passwordEncoder.encode("NewPassword123"))
                .thenReturn("new-encoded-password");

        userService.changePassword("suraj@example.com", request);

        assertEquals("new-encoded-password", user.getPassword());

        verify(userRepository).save(user);

        verify(refreshTokenFamilyService)
                .revokeAllUserTokens(user);
    }

    @Test
    void shouldRejectIncorrectCurrentPassword() {

        User user = new User();
        user.setEmail("suraj@example.com");
        user.setPassword("old-encoded-password");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("WrongPassword123");
        request.setNewPassword("NewPassword123");

        when(userRepository.findByEmail("suraj@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "WrongPassword123",
                "old-encoded-password"
        )).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.changePassword(
                        "suraj@example.com", request
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(refreshTokenFamilyService);
    }

    @Test
    void shouldRejectSamePassword() {

        User user = new User();
        user.setEmail("suraj@example.com");
        user.setPassword("old-encoded-password");

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("OldPassword123");
        request.setNewPassword("OldPassword123");

        when(userRepository.findByEmail("suraj@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "OldPassword123",
                "old-encoded-password"
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.changePassword(
                        "suraj@example.com", request
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(refreshTokenFamilyService);
    }
}
