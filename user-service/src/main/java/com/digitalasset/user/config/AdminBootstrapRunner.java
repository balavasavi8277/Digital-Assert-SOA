package com.digitalasset.user.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;

/**
 * Creates the first ADMIN account when ADMIN_USERNAME and ADMIN_PASSWORD are provided.
 * Public registration can only create USER accounts, so a deployed system needs this once.
 */
@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);
    static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminBootstrapRunner(UserRepository users,
                                PasswordEncoder encoder,
                                @Value("${app.bootstrap-admin.username:}") String username,
                                @Value("${app.bootstrap-admin.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            log.warn("Admin bootstrap skipped: ADMIN_PASSWORD must have at least {} characters", MIN_PASSWORD_LENGTH);
            return;
        }
        if (users.existsByUsername(username)) {
            log.info("Admin bootstrap skipped: user '{}' already exists", username);
            return;
        }
        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(encoder.encode(password));
        admin.setRole("ADMIN");
        users.save(admin);
        log.info("Bootstrap admin '{}' created", username);
    }
}
