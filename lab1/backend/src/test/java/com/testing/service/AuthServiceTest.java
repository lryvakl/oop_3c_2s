package com.testing.service;

import com.testing.dao.DaoFactory;
import com.testing.dao.UserDao;
import com.testing.dto.Dtos.LoginRequest;
import com.testing.dto.Dtos.RegisterRequest;
import com.testing.model.Role;
import com.testing.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserDao userDao;
    private MockedStatic<DaoFactory> staticDao;
    private AuthService svc;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        staticDao = mockStatic(DaoFactory.class);
        staticDao.when(DaoFactory::users).thenReturn(userDao);
        svc = new AuthService();
    }

    @AfterEach
    void tearDown() { staticDao.close(); }

    @Test
    void login_validBcryptHash_returnsToken() {
        String hash = BCrypt.hashpw("secret", BCrypt.gensalt(4));
        when(userDao.findByUsername("alice")).thenReturn(Optional.of(
                User.builder().id(1L).username("alice").password(hash).role(Role.STUDENT).build()));

        var resp = svc.login(LoginRequest.builder().username("alice").password("secret").build());

        assertThat(resp.getToken()).isNotBlank();
        assertThat(resp.getRole()).isEqualTo("STUDENT");
        assertThat(resp.getUsername()).isEqualTo("alice");
    }

    @Test
    void login_wrongPassword_throws() {
        String hash = BCrypt.hashpw("secret", BCrypt.gensalt(4));
        when(userDao.findByUsername("alice")).thenReturn(Optional.of(
                User.builder().id(1L).username("alice").password(hash).role(Role.STUDENT).build()));

        assertThatThrownBy(() -> svc.login(
                LoginRequest.builder().username("alice").password("wrong").build()))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void login_unknownUser_throws() {
        when(userDao.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> svc.login(
                LoginRequest.builder().username("ghost").password("x").build()))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void register_persistsAndReturnsToken() {
        when(userDao.findByUsername("new")).thenReturn(Optional.empty());
        when(userDao.create(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        var resp = svc.register(RegisterRequest.builder()
                .username("new").password("pass").role("TEACHER").build());

        assertThat(resp.getToken()).isNotBlank();
        assertThat(resp.getRole()).isEqualTo("TEACHER");
        verify(userDao).create(any(User.class));
    }

    @Test
    void register_duplicateUsername_throws() {
        when(userDao.findByUsername("taken")).thenReturn(Optional.of(
                User.builder().id(1L).username("taken").build()));
        assertThatThrownBy(() -> svc.register(RegisterRequest.builder()
                .username("taken").password("pass").role("STUDENT").build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("taken");
    }

    @Test
    void register_invalidRole_throws() {
        when(userDao.findByUsername("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> svc.register(RegisterRequest.builder()
                .username("x").password("pass").role("ADMIN").build()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("role");
    }

    @Test
    void register_shortPassword_throws() {
        assertThatThrownBy(() -> svc.register(RegisterRequest.builder()
                .username("x").password("ab").role("STUDENT").build()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
