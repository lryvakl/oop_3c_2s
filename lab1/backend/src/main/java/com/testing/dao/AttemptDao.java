package com.testing.dao;

import com.testing.config.ConnectionPool;
import com.testing.model.Attempt;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AttemptDao {

    public record AttemptRow(Long id, String username, int score, int maxScore, LocalDateTime finishedAt) {}

    public List<AttemptRow> findByTest(long testId) {
        String sql = """
            SELECT a.id, u.username, a.score, a.max_score, a.finished_at
              FROM attempts a
              JOIN users u ON u.id = a.student_id
             WHERE a.test_id = ?
             ORDER BY a.finished_at DESC
            """;
        List<AttemptRow> out = new ArrayList<>();
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, testId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new AttemptRow(
                            rs.getLong(1), rs.getString(2),
                            rs.getInt(3), rs.getInt(4),
                            rs.getTimestamp(5).toLocalDateTime()));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }

    public Attempt save(Attempt a) {
        String sql = "INSERT INTO attempts(student_id,test_id,score,max_score) VALUES (?,?,?,?) RETURNING id, finished_at";
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, a.getStudentId());
            ps.setLong(2, a.getTestId());
            ps.setInt(3, a.getScore());
            ps.setInt(4, a.getMaxScore());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                a.setId(rs.getLong(1));
                a.setFinishedAt(rs.getTimestamp(2).toLocalDateTime());
                return a;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
