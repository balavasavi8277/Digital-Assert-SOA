package com.digitalasset.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.digitalasset.user.config.AdminBootstrapRunner;
import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapRunnerTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;

    @Test
    void createsEncodedAdminWhenCredentialsAreProvided() {
        when(users.existsByUsername("admin")).thenReturn(false);
        when(encoder.encode("Admin@12345")).thenReturn("encoded");

        new AdminBootstrapRunner(users, encoder, "admin", "Admin@12345").run();

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertThat(saved.getValue().getUsername()).isEqualTo("admin");
        assertThat(saved.getValue().getPassword()).isEqualTo("encoded");
        assertThat(saved.getValue().getRole()).isEqualTo("ADMIN");
    }

    @Test
    void doesNothingWhenCredentialsAreMissing() {
        new AdminBootstrapRunner(users, encoder, "", "").run();
        new AdminBootstrapRunner(users, encoder, "admin", "").run();
        new AdminBootstrapRunner(users, encoder, null, null).run();

        verifyNoInteractions(users, encoder);
    }

    @Test
    void doesNotOverwriteExistingUser() {
        when(users.existsByUsername("admin")).thenReturn(true);

        new AdminBootstrapRunner(users, encoder, "admin", "Admin@12345").run();

        verify(users, never()).save(any());
    }

    @Test
    void rejectsShortPassword() {
        new AdminBootstrapRunner(users, encoder, "admin", "short").run();

        verifyNoInteractions(users, encoder);
    }
}
