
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthLoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    // Generates a unique email for every test.
    private String uniqueEmail() {
        return "login-" + UUID.randomUUID() + "@example.com";
    }

    // Registers a user before testing login.
    private void registerUser(String email, String password) throws Exception {

        Map<String, String> request = Map.of(
                "name", "Login Test User",
                "email", email,
                "password", password
        );

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // Sends a login request with the supplied credentials.
    private org.springframework.test.web.servlet.ResultActions performLogin(
            String email, String password) throws Exception {

        Map<String, String> request = Map.of(
                "email", email,
                "password", password
        );

        return mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    // TEST 1: Verify successful login.
    @Test
    void shouldLoginSuccessfully() throws Exception {

        String email = uniqueEmail();
        String password = "Password123";

        registerUser(email, password);

        performLogin(email, password)
                .andExpect(status().isOk());
    }

    // TEST 2: Verify access token generation.
    @Test
    void shouldGenerateAccessToken() throws Exception {

        String email = uniqueEmail();
        String password = "Password123";

        registerUser(email, password);

        performLogin(email, password)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    // TEST 3: Verify refresh token generation.
    @Test
    void shouldGenerateRefreshToken() throws Exception {

        String email = uniqueEmail();
        String password = "Password123";

        registerUser(email, password);

        performLogin(email, password)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    // TEST 4: Verify the token type is Bearer.
    @Test
    void shouldReturnBearerTokenType() throws Exception {

        String email = uniqueEmail();
        String password = "Password123";

        registerUser(email, password);

        performLogin(email, password)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    // TEST 5: Verify login fails with an incorrect password.
    @Test
    void shouldRejectLoginWithIncorrectPassword() throws Exception {

        String email = uniqueEmail();

        registerUser(email, "Password123");

        performLogin(email, "WrongPassword123")
                .andExpect(status().isUnauthorized());
    }

    // TEST 6: Verify login fails for an unregistered email.
    @Test
    void shouldRejectLoginWithUnregisteredEmail() throws Exception {

        performLogin(uniqueEmail(), "Password123")
                .andExpect(status().isUnauthorized());
    }

    // TEST 7: Verify invalid email format is rejected.
    @Test
    void shouldRejectLoginWithInvalidEmail() throws Exception {

        performLogin("invalid-email", "Password123")
                .andExpect(status().isBadRequest());
    }

    // TEST 8: Verify blank email is rejected.
    @Test
    void shouldRejectLoginWithBlankEmail() throws Exception {

        performLogin("", "Password123")
                .andExpect(status().isBadRequest());
    }

    // TEST 9: Verify blank password is rejected.
    @Test
    void shouldRejectLoginWithBlankPassword() throws Exception {

        performLogin(uniqueEmail(), "")
                .andExpect(status().isBadRequest());
    }

    // TEST 10: Verify missing password is rejected.
    @Test
    void shouldRejectLoginWithMissingPassword() throws Exception {

        Map<String, String> request = Map.of(
                "email", uniqueEmail()
        );

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
