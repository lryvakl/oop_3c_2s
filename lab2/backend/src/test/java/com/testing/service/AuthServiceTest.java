package com.testing.service;

import com.testing.dto.Dtos.*;
import com.testing.entity.Role;
import com.testing.entity.User;
import com.testing.config.AppProperties;
import com.testing.repository.UserRepository;
import com.testing.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UserRepository users;
    private PasswordEncoder encoder;
    private JwtService jwt;
    private AuthService service;

    @BeforeEach
    void setUp() {
        users = Mockito.mock(UserRepository.class);
        encoder = Mockito.mock(PasswordEncoder.class);
        AppProperties props = new AppProperties();
        props.getJwt().setSecret("test-secret-test-secret-test-secret-test");
        jwt = new JwtService(props) {
            @Override public String issue(User u) { return "TOKEN"; }
        };
        service = new AuthService(users, encoder, jwt);
    }

    @Test
    void registerSuccess() {
        when(users.existsByUsername("alice")).thenReturn(false);
        when(encoder.encode("secret")).thenReturn("HASH");
        when(users.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        LoginResponse r = service.register(RegisterRequest.builder()
                .username("alice").password("secret").role("STUDENT").build());

        assertThat(r.getToken()).isEqualTo("TOKEN");
        assertThat(r.getRole()).isEqualTo("STUDENT");
        assertThat(r.getUsername()).isEqualTo("alice");
    }

    @Test
    void registerDuplicate() {
        when(users.existsByUsername("alice")).thenReturn(true);
        assertThatThrownBy(() -> service.register(RegisterRequest.builder()
                .username("alice").password("secret").role("STUDENT").build()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void registerInvalidRole() {
        when(users.existsByUsername("alice")).thenReturn(false);
        assertThatThrownBy(() -> service.register(RegisterRequest.builder()
                .username("alice").password("secret").role("ADMIN").build()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void loginSuccess() {
        User u = User.builder().id(2L).username("bob").password("HASH").role(Role.TEACHER).build();
        when(users.findByUsername("bob")).thenReturn(Optional.of(u));
        when(encoder.matches("pw", "HASH")).thenReturn(true);

        LoginResponse r = service.login(LoginRequest.builder().username("bob").password("pw").build());
        assertThat(r.getToken()).isEqualTo("TOKEN");
        assertThat(r.getRole()).isEqualTo("TEACHER");
    }

    @Test
    void loginUnknownUser() {
        when(users.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.login(LoginRequest.builder().username("ghost").password("x").build()))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void loginBadPassword() {
        User u = User.builder().id(2L).username("bob").password("HASH").role(Role.STUDENT).build();
        when(users.findByUsername("bob")).thenReturn(Optional.of(u));
        when(encoder.matches("nope", "HASH")).thenReturn(false);
        assertThatThrownBy(() -> service.login(LoginRequest.builder().username("bob").password("nope").build()))
                .isInstanceOf(SecurityException.class);
    }
}
