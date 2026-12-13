
package com.shopsphere.auth.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthRefreshTokenIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    private static final String PASSWORD = "Password123";

    // Generates a unique email for every test.
    private String uniqueEmail() {
        return "refresh-" + UUID.randomUUID() + "@example.com";
    }

    // Registers a user before testing refresh-token operations.
    private void registerUser(String email) throws Exception {

        Map<String, String> request = Map.of(
                "name", "Refresh Test User",
                "email", email,
                "password", PASSWORD
        );

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // Logs in and returns the refresh token from the login response.
    @SuppressWarnings("unchecked")
    private String loginAndGetRefreshToken(String email) throws Exception {

        Map<String, String> request = Map.of(
                "email", email,
                "password", PASSWORD
        );

        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Map<String, Object> responseBody =
                objectMapper.readValue(response, Map.class);

        return (String) responseBody.get("refreshToken");
    }

    // Sends a refresh request using the supplied token.
    private ResultActions performRefresh(String refreshToken) throws Exception {

        Map<String, String> request = Map.of(
                "refreshToken", refreshToken
        );

        return mockMvc.perform(post("/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    // TEST 1: Verify successful refresh-token rotation.
    @Test
    void shouldRefreshTokensSuccessfully() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String oldRefreshToken = loginAndGetRefreshToken(email);

        performRefresh(oldRefreshToken)
                .andExpect(status().isOk());
    }

    // TEST 2: Verify a new access token is generated.
    @Test
    void shouldGenerateNewAccessToken() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String oldRefreshToken = loginAndGetRefreshToken(email);

        performRefresh(oldRefreshToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    // TEST 3: Verify a new refresh token is generated.
    @Test
    void shouldGenerateNewRefreshToken() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String oldRefreshToken = loginAndGetRefreshToken(email);

        performRefresh(oldRefreshToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    // TEST 4: Verify the response contains Bearer token type.
    @Test
    void shouldReturnBearerTokenType() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String oldRefreshToken = loginAndGetRefreshToken(email);

        performRefresh(oldRefreshToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    // TEST 5: Verify the old token cannot be reused after rotation.
    @Test
    void shouldRejectOldRefreshTokenAfterRotation() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String oldRefreshToken = loginAndGetRefreshToken(email);

        performRefresh(oldRefreshToken)
                .andExpect(status().isOk());

        performRefresh(oldRefreshToken)
                .andExpect(status().isUnauthorized());
    }

    // TEST 6: Verify an invalid refresh token is rejected.
    @Test
    void shouldRejectInvalidRefreshToken() throws Exception {

        performRefresh("invalid-refresh-token-" + UUID.randomUUID())
                .andExpect(status().isUnauthorized());
    }

    // TEST 7: Verify an unknown refresh token is rejected.
    @Test
    void shouldRejectUnknownRefreshToken() throws Exception {

        performRefresh(UUID.randomUUID().toString())
                .andExpect(status().isUnauthorized());
    }

    // TEST 8: Verify a blank refresh token is rejected.
    @Test
    void shouldRejectBlankRefreshToken() throws Exception {

        performRefresh("")
                .andExpect(status().isBadRequest());
    }

    // TEST 9: Verify a missing refresh-token field is rejected.
    @Test
    void shouldRejectMissingRefreshToken() throws Exception {

        Map<String, String> request = Map.of();

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // TEST 10: Verify reuse detection revokes the entire token family.
    @Test
    void shouldRevokeTokenFamilyWhenOldTokenIsReused() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String firstRefreshToken = loginAndGetRefreshToken(email);

        // Rotate the first token and obtain its replacement.
        String rotationResponse = performRefresh(firstRefreshToken)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Map<String, Object> responseBody =
                objectMapper.readValue(rotationResponse, Map.class);

        String secondRefreshToken =
                (String) responseBody.get("refreshToken");

        // Reusing the revoked first token should trigger family revocation.
        performRefresh(firstRefreshToken)
                .andExpect(status().isUnauthorized());

        // The replacement token should also be revoked.
        performRefresh(secondRefreshToken)
                .andExpect(status().isUnauthorized());
    }
}
