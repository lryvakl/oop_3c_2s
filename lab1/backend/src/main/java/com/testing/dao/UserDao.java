package com.testing.dao;

import com.testing.config.ConnectionPool;
import com.testing.model.Role;
import com.testing.model.User;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.Optional;

@Slf4j
public class UserDao {
    public User create(User u) {
        String sql = "INSERT INTO users(username,password,role) VALUES (?,?,?) RETURNING id";
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRole().name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                u.setId(rs.getLong(1));
                return u;
            }
        } catch (SQLException e) {
            log.error("create user failed", e);
            throw new RuntimeException(e);
        }
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password, role FROM users WHERE username = ?";
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(User.builder()
                            .id(rs.getLong("id"))
                            .username(rs.getString("username"))
                            .password(rs.getString("password"))
                            .role(Role.valueOf(rs.getString("role")))
                            .build());
                }
            }
        } catch (SQLException e) {
            log.error("findByUsername failed", e);
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }
}
