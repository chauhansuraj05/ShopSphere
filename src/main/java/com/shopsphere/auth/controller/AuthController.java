
package com.shopsphere.auth.controller;

import com.shopsphere.auth.dto.*;

import com.shopsphere.auth.service.AuthService;
import com.shopsphere.auth.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.shopsphere.auth.dto.ChangePasswordRequest;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/auth/register")
    public UserResponse register(
            @Valid @RequestBody RegisterRequest request) {

        return userService.registerUser(request);
    }

    @PostMapping("/auth/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }

    @GetMapping("/auth/profile")
    public String getProfile(Authentication authentication) {
        return "Welcome to ShopSphere, " + authentication.getName();
    }


    @PostMapping("/auth/refresh")
    public RefreshTokenResponse refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        return authService.refreshToken(request);
    }

    @PostMapping("/auth/logout")
    public String logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        authService.logout(request);

        return "Logged out successfully";
    }

    @PutMapping("/auth/change-password")
    public String changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        userService.changePassword(
                authentication.getName(),
                request
        );

        return "Password changed successfully";
    }

    @GetMapping("/auth/me")
    public UserResponse getCurrentUser(Authentication authentication) {

        return userService.getCurrentUser(
                authentication.getName()
        );
    }

}
