package com.digitalasset.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;
import com.digitalasset.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceLookupUnitTest {

    @Mock UserRepository repository;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;

    @Test
    void getUserByUsernameReturnsExistingUser() {
        User user = new User();
        user.setUsername("alice");
        when(repository.findByUsername("alice")).thenReturn(Optional.of(user));

        assertThat(service.getUserByUsername("alice")).isSameAs(user);
    }

    @Test
    void getUserByUsernameThrowsNotFoundForUnknownUser() {
        when(repository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserByUsername("ghost"))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
