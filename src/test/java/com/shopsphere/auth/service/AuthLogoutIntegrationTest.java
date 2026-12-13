
package com.shopsphere.auth.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthLogoutIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    private static final String PASSWORD = "Password123";

    // Generates a unique email for each test.
    private String uniqueEmail() {
        return "logout-" + UUID.randomUUID() + "@example.com";
    }

    // Registers a user before testing logout.
    private void registerUser(String email) throws Exception {

        Map<String, String> request = Map.of(
                "name", "Logout Test User",
                "email", email,
                "password", PASSWORD
        );

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // Logs in and returns the complete login response.
    private Map<String, Object> login(String email) throws Exception {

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

        return objectMapper.readValue(response, Map.class);
    }

    // Sends a logout request using the supplied refresh token.
    private org.springframework.test.web.servlet.ResultActions performLogout(
            String refreshToken) throws Exception {

        Map<String, String> request = Map.of(
                "refreshToken", refreshToken
        );

        return mockMvc.perform(post("/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    // TEST 1: Logout should succeed with a valid refresh token.
    @Test
    void shouldLogoutSuccessfully() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        Map<String, Object> loginResponse = login(email);
        String refreshToken = (String) loginResponse.get("refreshToken");

        performLogout(refreshToken)
                .andExpect(status().isOk());
    }

    // TEST 2: Logout should return the expected success message.
    @Test
    void shouldReturnLogoutSuccessMessage() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String refreshToken =
                (String) login(email).get("refreshToken");

        performLogout(refreshToken)
                .andExpect(status().isOk())
                .andExpect(content().string("Logged out successfully"));
    }

    // TEST 3: A logged-out refresh token must not work again.
    @Test
    void shouldRejectRefreshTokenAfterLogout() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String refreshToken =
                (String) login(email).get("refreshToken");

        performLogout(refreshToken)
                .andExpect(status().isOk());

        Map<String, String> refreshRequest = Map.of(
                "refreshToken", refreshToken
        );

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isUnauthorized());
    }

    // TEST 4: Logging out twice should remain successful.
    @Test
    void shouldAllowRepeatedLogout() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String refreshToken =
                (String) login(email).get("refreshToken");

        performLogout(refreshToken)
                .andExpect(status().isOk());

        performLogout(refreshToken)
                .andExpect(status().isOk());
    }

    // TEST 5: An unknown refresh token is ignored by the current implementation.
    @Test
    void shouldReturnSuccessForUnknownRefreshToken() throws Exception {

        String unknownToken = UUID.randomUUID().toString();

        performLogout(unknownToken)
                .andExpect(status().isOk())
                .andExpect(content().string("Logged out successfully"));
    }

    // TEST 6: A blank refresh token should be rejected.
    @Test
    void shouldRejectBlankRefreshToken() throws Exception {

        performLogout("")
                .andExpect(status().isBadRequest());
    }

    // TEST 7: A missing refresh-token field should be rejected.
    @Test
    void shouldRejectMissingRefreshToken() throws Exception {

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest());
    }

    // TEST 8: Logout should not immediately invalidate an existing access token.
    @Test
    void shouldKeepAccessTokenValidAfterLogout() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        Map<String, Object> loginResponse = login(email);

        String accessToken = (String) loginResponse.get("accessToken");
        String refreshToken = (String) loginResponse.get("refreshToken");

        performLogout(refreshToken)
                .andExpect(status().isOk());

        mockMvc.perform(get("/auth/profile")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome to ShopSphere, " + email));
    }
}
