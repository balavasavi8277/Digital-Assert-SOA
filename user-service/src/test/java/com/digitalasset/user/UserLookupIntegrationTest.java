package com.digitalasset.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;
import com.digitalasset.user.security.JwtService;

/**
 * Covers the endpoint used by Asset Service to verify asset owners, and the optional admin bootstrap.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:user-lookup;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false",
    "app.jwt.secret=Review2IntegrationTestSecretKeyMustBeLongEnough123456",
    "app.bootstrap-admin.username=bootadmin",
    "app.bootstrap-admin.password=BootAdmin@123"
})
class UserLookupIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired JwtService jwt;

    @BeforeEach
    void seed() {
        if (!users.existsByUsername("lookupuser")) {
            User u = new User();
            u.setUsername("lookupuser");
            u.setPassword("not-used");
            users.save(u);
        }
    }

    private String bearer(String role) {
        return "Bearer " + jwt.generateToken("tester", role);
    }

    @Test
    void existingUserIsFoundByUsername() throws Exception {
        mvc.perform(get("/api/users/by-username/lookupuser").header("Authorization", bearer("USER")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("lookupuser"));
    }

    @Test
    void unknownUsernameReturnsNotFound() throws Exception {
        mvc.perform(get("/api/users/by-username/nobody").header("Authorization", bearer("USER")))
            .andExpect(status().isNotFound());
    }

    @Test
    void lookupRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/users/by-username/lookupuser")).andExpect(status().isUnauthorized());
    }

    @Test
    void bootstrapAdminIsCreatedWithAdminRoleAtStartup() throws Exception {
        User admin = users.findByUsername("bootadmin").orElseThrow();
        assertThat(admin.getRole()).isEqualTo("ADMIN");
        assertThat(admin.getPassword()).isNotEqualTo("BootAdmin@123");
    }
}
