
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthChangePasswordIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    private static final String OLD_PASSWORD = "Password123";
    private static final String NEW_PASSWORD = "NewPassword456";

    // Generates a unique email for every test.
    private String uniqueEmail() {
        return "password-" + UUID.randomUUID() + "@example.com";
    }

    // Registers a new user.
    private void registerUser(String email) throws Exception {

        Map<String, String> request = Map.of(
                "name", "Password Test User",
                "email", email,
                "password", OLD_PASSWORD
        );

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // Logs in and returns access and refresh tokens.
    private Map<String, Object> login(String email, String password)
            throws Exception {

        Map<String, String> request = Map.of(
                "email", email,
                "password", password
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

    // Sends an authenticated password-change request.
    private org.springframework.test.web.servlet.ResultActions changePassword(
            String accessToken,
            String currentPassword,
            String newPassword) throws Exception {

        Map<String, String> request = Map.of(
                "currentPassword", currentPassword,
                "newPassword", newPassword
        );

        return mockMvc.perform(put("/auth/change-password")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    // TEST 1: Password should change successfully.
    @Test
    void shouldChangePasswordSuccessfully() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, OLD_PASSWORD, NEW_PASSWORD)
                .andExpect(status().isOk())
                .andExpect(content().string("Password changed successfully"));
    }

    // TEST 2: Old password should no longer work.
    @Test
    void shouldRejectOldPasswordAfterChange() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, OLD_PASSWORD, NEW_PASSWORD)
                .andExpect(status().isOk());

        Map<String, String> request = Map.of(
                "email", email,
                "password", OLD_PASSWORD
        );

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // TEST 3: New password should work for login.
    @Test
    void shouldLoginWithNewPassword() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, OLD_PASSWORD, NEW_PASSWORD)
                .andExpect(status().isOk());

        Map<String, Object> response = login(email, NEW_PASSWORD);

        org.junit.jupiter.api.Assertions.assertNotNull(
                response.get("accessToken")
        );

        org.junit.jupiter.api.Assertions.assertNotNull(
                response.get("refreshToken")
        );
    }

    // TEST 4: Incorrect current password should be rejected.
    @Test
    void shouldRejectIncorrectCurrentPassword() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, "WrongPassword123", NEW_PASSWORD)
                .andExpect(status().isBadRequest());
    }

    // TEST 5: Reusing the current password should be rejected.
    @Test
    void shouldRejectSamePassword() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, OLD_PASSWORD, OLD_PASSWORD)
                .andExpect(status().isBadRequest());
    }

    // TEST 6: A password shorter than 8 characters should be rejected.
    @Test
    void shouldRejectShortNewPassword() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, OLD_PASSWORD, "Short1")
                .andExpect(status().isBadRequest());
    }

    // TEST 7: Blank current password should be rejected.
    @Test
    void shouldRejectBlankCurrentPassword() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, "", NEW_PASSWORD)
                .andExpect(status().isBadRequest());
    }

    // TEST 8: Blank new password should be rejected.
    @Test
    void shouldRejectBlankNewPassword() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        changePassword(accessToken, OLD_PASSWORD, "")
                .andExpect(status().isBadRequest());
    }

    // TEST 9: Missing request fields should be rejected.
    @Test
    void shouldRejectMissingPasswordFields() throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        String accessToken =
                (String) login(email, OLD_PASSWORD).get("accessToken");

        mockMvc.perform(put("/auth/change-password")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest());
    }

    // TEST 10: Changing the password should revoke existing refresh tokens.
    @Test
    void shouldRevokeExistingRefreshTokensAfterPasswordChange()
            throws Exception {

        String email = uniqueEmail();
        registerUser(email);

        Map<String, Object> loginResponse = login(email, OLD_PASSWORD);

        String accessToken = (String) loginResponse.get("accessToken");
        String refreshToken = (String) loginResponse.get("refreshToken");

        changePassword(accessToken, OLD_PASSWORD, NEW_PASSWORD)
                .andExpect(status().isOk());

        Map<String, String> refreshRequest = Map.of(
                "refreshToken", refreshToken
        );

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isUnauthorized());
    }
}
