
package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.RegisterRequest;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthRegistrationIntegrationTest {

    // MockMvc sends HTTP requests to our application during testing.
    @Autowired
    private MockMvc mockMvc;

    // Converts Java request objects into JSON.
    @Autowired
    private JsonMapper objectMapper;

    // Used to verify that registered users are saved in PostgreSQL.
    @Autowired
    private UserRepository userRepository;

    // Used to verify BCrypt password hashing.
    @Autowired
    private PasswordEncoder passwordEncoder;


    // =========================================================
    // 1. SUCCESSFUL REGISTRATION TESTS
    // =========================================================

    // Test 1: Verify that a user can register with valid details.
    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Integration Test User");
        request.setEmail("integration-test@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }


    // Test 2: Verify that a password with exactly 6 characters is accepted.
    @Test
    void shouldRegisterUserWithMinimumPasswordLength() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Boundary Test User");
        request.setEmail("boundary-test@example.com");
        request.setPassword("123456");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }


    // Test 3: Verify that passwords longer than 6 characters are accepted.
    @Test
    void shouldRegisterUserWithPasswordAboveMinimumLength() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Above Minimum User");
        request.setEmail("above-minimum@example.com");
        request.setPassword("1234567");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }


    // Test 4: Verify that the registration API returns user details.
    @Test
    void shouldReturnRegisteredUserDetails() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Response Test User");
        request.setEmail("response-test@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Response Test User"))
                .andExpect(jsonPath("$.email").value("response-test@example.com"));
    }


    // =========================================================
    // 2. DUPLICATE EMAIL TEST
    // =========================================================

    // Test 5: First registration succeeds; registering the same email again fails.
    @Test
    void shouldRejectRegistrationWithDuplicateEmail() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Duplicate Test User");
        request.setEmail("duplicate-test@example.com");
        request.setPassword("Password123");

        String requestBody = objectMapper.writeValueAsString(request);

        // First registration should succeed.
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        // Second registration with the same email should return 409.
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());
    }


    // =========================================================
    // 3. NAME VALIDATION TESTS
    // =========================================================

    // Test 6: Reject an empty name.
    @Test
    void shouldRejectRegistrationWithBlankName() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("");
        request.setEmail("blank-name@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 7: Reject a name containing only spaces.
    @Test
    void shouldRejectRegistrationWithWhitespaceOnlyName() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("     ");
        request.setEmail("whitespace-name@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 8: Reject a null name.
    @Test
    void shouldRejectRegistrationWithNullName() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName(null);
        request.setEmail("null-name@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // =========================================================
    // 4. EMAIL VALIDATION TESTS
    // =========================================================

    // Test 9: Reject an email with an invalid format.
    @Test
    void shouldRejectRegistrationWithInvalidEmail() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("invalid-email");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 10: Reject an empty email.
    @Test
    void shouldRejectRegistrationWithBlankEmail() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 11: Reject a null email.
    @Test
    void shouldRejectRegistrationWithNullEmail() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail(null);
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 12: Reject an email containing spaces.
    @Test
    void shouldRejectRegistrationWithEmailContainingSpaces() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("test user@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 13: Reject an email with a missing domain.
    @Test
    void shouldRejectRegistrationWithEmailMissingDomain() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("user@");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 14: Reject an email without an @ symbol.
    @Test
    void shouldRejectRegistrationWithEmailMissingAtSymbol() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("userexample.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // =========================================================
    // 5. PASSWORD VALIDATION TESTS
    // =========================================================

    // Test 15: Reject a password shorter than 6 characters.
    @Test
    void shouldRejectRegistrationWithShortPassword() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Short Password User");
        request.setEmail("short-password@example.com");
        request.setPassword("12345");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 16: Reject an empty password.
    @Test
    void shouldRejectRegistrationWithBlankPassword() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("blank-password@example.com");
        request.setPassword("");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 17: Reject a password containing only spaces.
    @Test
    void shouldRejectRegistrationWithWhitespacePassword() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("whitespace-password@example.com");
        request.setPassword("      ");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // Test 18: Reject a null password.
    @Test
    void shouldRejectRegistrationWithNullPassword() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("null-password@example.com");
        request.setPassword(null);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    // =========================================================
    // 6. PASSWORD SECURITY TESTS
    // =========================================================

    // Test 19: Verify that the original password is stored as a BCrypt hash.
    @Test
    void shouldStoreEncodedPassword() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Password Security User");
        request.setEmail("password-security@example.com");
        request.setPassword("Password123");

        // Register through the actual HTTP endpoint.
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Retrieve the saved user from PostgreSQL.
        User savedUser = userRepository.findByEmail(
                "password-security@example.com"
        ).orElseThrow();

        // Stored password must not be the original plain-text password.
        assertNotEquals("Password123", savedUser.getPassword());

        // BCrypt must match the original password with its stored hash.
        assertTrue(passwordEncoder.matches(
                "Password123",
                savedUser.getPassword()
        ));
    }


    // Test 20: Verify that the API response never exposes the password.
    @Test
    void shouldNotReturnPasswordInRegistrationResponse() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Secure Response User");
        request.setEmail("secure-response@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
    }


    // =========================================================
    // 7. USER ROLE TEST
    // =========================================================

    // Test 21: Verify that newly registered users receive the USER role.
    @Test
    void shouldAssignDefaultUserRole() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Role Test User");
        request.setEmail("role-test@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        User savedUser = userRepository.findByEmail(
                "role-test@example.com"
        ).orElseThrow();

        assertEquals("USER", savedUser.getRole());
    }


    // =========================================================
    // 8. DATABASE PERSISTENCE TEST
    // =========================================================

    // Test 22: Verify that registration saves user information in PostgreSQL.
    @Test
    void shouldPersistRegisteredUserInDatabase() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("Database Test User");
        request.setEmail("database-test@example.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Fetch the newly registered user from the database.
        User savedUser = userRepository.findByEmail(
                "database-test@example.com"
        ).orElseThrow();

        // Verify that the correct information was saved.
        assertEquals("Database Test User", savedUser.getName());
        assertEquals("database-test@example.com", savedUser.getEmail());
        assertEquals("USER", savedUser.getRole());
    }

}
