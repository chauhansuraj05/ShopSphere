
package com.shopsphere.auth.service;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    private JwtService jwtService;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(SECRET, 86400000);

        userDetails = User.withUsername("suraj@example.com")
                .password("password")
                .authorities("USER")
                .build();
    }

    @Test
    void shouldGenerateJwtTokenSuccessfully() {

        String token = jwtService.generateToken("suraj@example.com");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractUsernameFromToken() {

        String token = jwtService.generateToken("suraj@example.com");

        String username = jwtService.extractUsername(token);

        assertEquals("suraj@example.com", username);
    }

    @Test
    void shouldValidateTokenSuccessfully() {

        String token = jwtService.generateToken("suraj@example.com");

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertTrue(result);
    }

    @Test
    void shouldRejectTokenWithDifferentUsername() {

        String token = jwtService.generateToken("another@example.com");

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertFalse(result);
    }

    @Test
    void shouldRejectExpiredToken() {

        JwtService expiredJwtService = new JwtService(SECRET, -1000);

        String token =
                expiredJwtService.generateToken("suraj@example.com");

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertFalse(result);
    }

    @Test
    void shouldRejectTokenWithInvalidSignature() {

        String token = jwtService.generateToken("suraj@example.com");

        String anotherSecret =
                "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=";

        JwtService anotherJwtService =
                new JwtService(anotherSecret, 86400000);

        assertFalse(
                anotherJwtService.isTokenValid(token, userDetails)
        );
    }

    @Test
    void shouldRejectMalformedToken() {

        assertFalse(
                jwtService.isTokenValid("invalid.jwt.token", userDetails)
        );
    }

    @Test
    void shouldThrowExceptionWhenExtractingMalformedToken() {

        assertThrows(
                JwtException.class,
                () -> jwtService.extractUsername("invalid.jwt.token")
        );
    }
}
