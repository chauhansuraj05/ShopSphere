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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthProfileIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    private static final String PASSWORD = "Password123";

    // Generates a unique email for every test.
    private String uniqueEmail() {
        return "profile-" + UUID.randomUUID() + "@example.com";
    }

    // Registers a new user.
    private void registerUser(String email) throws Exception {

        Map<String, String> request = Map.of(
                "name", "Profile Test User",
                "email", email,
                "password", PASSWORD
        );

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // Logs in and returns the response containing the JWT.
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

    // TEST 1: Authenticated user can access the profile endpoint.
    @Test
    void shouldAccessProfileWithValidToken() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/profile")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());
    }

    // TEST 2: Profile endpoint should return the correct welcome message.
    @Test
    void shouldReturnCorrectProfileMessage() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/profile")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Welcome to ShopSphere, " + email
                ));
    }

    // TEST 3: Unauthenticated user cannot access the profile endpoint.
    @Test
    void shouldRejectUnauthenticatedProfileRequest() throws Exception {

        mockMvc.perform(get("/auth/profile"))
                .andExpect(status().isUnauthorized());
    }

    // TEST 4: Authenticated user can access the current-user endpoint.
    @Test
    void shouldAccessCurrentUserEndpointWithValidToken() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());
    }

    // TEST 5: Current-user response should contain the correct ID.
    @Test
    void shouldReturnCorrectUserId() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber());
    }

    // TEST 6: Current-user response should contain the correct name.
    @Test
    void shouldReturnCorrectUserName() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Profile Test User"));
    }

    // TEST 7: Current-user response should contain the correct email.
    @Test
    void shouldReturnCorrectUserEmail() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    // TEST 8: Current-user response should contain the correct role.
    @Test
    void shouldReturnCorrectUserRole() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    // TEST 9: Unauthenticated user cannot access the current-user endpoint.
    @Test
    void shouldRejectUnauthenticatedCurrentUserRequest() throws Exception {

        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    // TEST 10: User response must never expose the password.
    @Test
    void shouldNotExposePasswordInUserResponse() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email).get("accessToken");

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}
