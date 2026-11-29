package com.digitalasset.user;

import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;
import com.digitalasset.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {
    @Mock UserRepository repository;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;

    @Test
    void createUserEncodesPasswordAndAssignsUserRole() {
        User input = new User();
        input.setUsername("newuser");
        input.setPassword("Student@123");
        when(repository.existsByUsername("newuser")).thenReturn(false);
        when(encoder.encode("Student@123")).thenReturn("encoded-password");
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = service.createUser(input);

        assertThat(saved.getPassword()).isEqualTo("encoded-password");
        assertThat(saved.getRole()).isEqualTo("USER");
        verify(repository).save(input);
    }

    @Test
    void duplicateUsernameReturnsConflict() {
        User input = new User();
        input.setUsername("existing");
        when(repository.existsByUsername("existing")).thenReturn(true);

        assertThatThrownBy(() -> service.createUser(input))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
        verify(repository, never()).save(any());
    }

    @Test
    void missingUserReturnsNotFound() {
        when(repository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserById(77L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
