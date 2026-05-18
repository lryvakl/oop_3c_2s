package com.testing.dao;

import com.testing.config.ConnectionPool;
import com.testing.model.Subject;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class SubjectDao {

    public List<Subject> findAll() {
        List<Subject> out = new ArrayList<>();
        String sql = "SELECT id,name,teacher_id FROM subjects ORDER BY id";
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(Subject.builder()
                        .id(rs.getLong(1)).name(rs.getString(2))
                        .teacherId(rs.getObject(3, Long.class)).build());
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }

    public Subject create(Subject s) {
        String sql = "INSERT INTO subjects(name,teacher_id) VALUES (?,?) RETURNING id";
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            if (s.getTeacherId() == null) ps.setNull(2, Types.BIGINT);
            else ps.setLong(2, s.getTeacherId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setId(rs.getLong(1));
                return s;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
