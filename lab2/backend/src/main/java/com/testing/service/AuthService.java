package com.testing.service;

import com.testing.dto.Dtos.*;
import com.testing.entity.Role;
import com.testing.entity.User;
import com.testing.repository.UserRepository;
import com.testing.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @Transactional
    public LoginResponse register(RegisterRequest req) {
        if (users.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("username already taken");
        }
        Role role;
        try { role = Role.valueOf(req.getRole()); }
        catch (Exception e) { throw new IllegalArgumentException("role must be TEACHER or STUDENT"); }

        User u = users.save(User.builder()
                .username(req.getUsername())
                .password(encoder.encode(req.getPassword()))
                .role(role)
                .build());

        log.info("registered user={} role={}", u.getUsername(), u.getRole());
        return LoginResponse.builder()
                .token(jwt.issue(u))
                .role(u.getRole().name())
                .username(u.getUsername())
                .build();
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        User u = users.findByUsername(req.getUsername())
                .orElseThrow(() -> new SecurityException("invalid credentials"));

        boolean ok;
        try { ok = encoder.matches(req.getPassword(), u.getPassword()); }
        catch (Exception e) { ok = false; }
        if (!ok) throw new SecurityException("invalid credentials");

        log.info("login success user={}", u.getUsername());
        return LoginResponse.builder()
                .token(jwt.issue(u))
                .role(u.getRole().name())
                .username(u.getUsername())
                .build();
    }
}
