package com.digitalasset.user;

import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:user-review2;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false",
    "app.jwt.secret=Review2IntegrationTestSecretKeyMustBeLongEnough123456"
})
class UserServiceIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper mapper;

    @BeforeEach
    void cleanDatabase() {
        users.deleteAll();
    }

    private String registerAndLogin(String username) throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"Student@123\"}"))
            .andExpect(status().isCreated());
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"Student@123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("token").asText();
    }

    @Test
    void registerLoginAndReadUsersWithJwt() throws Exception {
        String token = registerAndLogin("reviewuser");
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].username").value("reviewuser"));
    }

    @Test
    void protectedEndpointRejectsMissingAndInvalidTokens() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").header("Authorization", "Bearer invalid-token"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void userCannotCreateAnotherUserButAdminCan() throws Exception {
        String userToken = registerAndLogin("regularuser");
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"blockeduser\",\"password\":\"Student@123\"}"))
            .andExpect(status().isForbidden());

        User admin = new User();
        admin.setUsername("reviewadmin");
        admin.setPassword(encoder.encode("Admin@12345"));
        admin.setRole("ADMIN");
        users.save(admin);

        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"reviewadmin\",\"password\":\"Admin@12345\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String adminToken = mapper.readTree(login).get("token").asText();

        mvc.perform(post("/api/users").header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"createdbyadmin\",\"password\":\"Student@123\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("createdbyadmin"));
        assertThat(users.existsByUsername("createdbyadmin")).isTrue();
    }

    @Test
    void registrationValidatesInputAndRejectsDuplicateUsername() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"ab\",\"password\":\"123\"}"))
            .andExpect(status().isBadRequest());
        registerAndLogin("duplicateuser");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"duplicateuser\",\"password\":\"Student@123\"}"))
            .andExpect(status().isConflict());
    }
}
