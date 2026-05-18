package com.testing.dao;

import com.testing.config.ConnectionPool;
import com.testing.model.AnswerOption;
import com.testing.model.Question;
import com.testing.model.Test;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.*;

@Slf4j
public class TestDao {

    public List<Test> findAll() {
        List<Test> out = new ArrayList<>();
        String sql = "SELECT id,subject_id,title,description,created_at FROM tests ORDER BY id";
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(Test.builder()
                        .id(rs.getLong(1)).subjectId(rs.getLong(2))
                        .title(rs.getString(3)).description(rs.getString(4))
                        .createdAt(rs.getTimestamp(5).toLocalDateTime()).build());
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }

    public record TestWithAttempt(Test test, Integer score, Integer maxScore,
                                  java.time.LocalDateTime finishedAt) {}

    public List<TestWithAttempt> findAllWithLatestAttempt(long studentId) {
        String sql = """
            SELECT t.id, t.subject_id, t.title, t.description, t.created_at,
                   a.score, a.max_score, a.finished_at
              FROM tests t
              LEFT JOIN LATERAL (
                   SELECT score, max_score, finished_at
                     FROM attempts
                    WHERE test_id = t.id AND student_id = ?
                    ORDER BY finished_at DESC
                    LIMIT 1
              ) a ON TRUE
             ORDER BY t.id
            """;
        List<TestWithAttempt> out = new ArrayList<>();
        try (Connection c = ConnectionPool.getInstance().ds().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Test t = Test.builder()
                            .id(rs.getLong(1)).subjectId(rs.getLong(2))
                            .title(rs.getString(3)).description(rs.getString(4))
                            .createdAt(rs.getTimestamp(5).toLocalDateTime()).build();
                    int score = rs.getInt(6);
                    Integer s = rs.wasNull() ? null : score;
                    int max = rs.getInt(7);
                    Integer m = rs.wasNull() ? null : max;
                    Timestamp ts = rs.getTimestamp(8);
                    out.add(new TestWithAttempt(t, s, m, ts == null ? null : ts.toLocalDateTime()));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return out;
    }

    public Optional<Test> findFull(long id) {
        try (Connection c = ConnectionPool.getInstance().ds().getConnection()) {
            Test t;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id,subject_id,title,description,created_at FROM tests WHERE id=?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    t = Test.builder().id(rs.getLong(1)).subjectId(rs.getLong(2))
                            .title(rs.getString(3)).description(rs.getString(4))
                            .createdAt(rs.getTimestamp(5).toLocalDateTime())
                            .questions(new ArrayList<>()).build();
                }
            }
            Map<Long, Question> qMap = new LinkedHashMap<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id,text,multi FROM questions WHERE test_id=? ORDER BY id")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Question q = Question.builder()
                                .id(rs.getLong(1)).testId(id)
                                .text(rs.getString(2)).multi(rs.getBoolean(3))
                                .options(new ArrayList<>()).build();
                        qMap.put(q.getId(), q);
                        t.getQuestions().add(q);
                    }
                }
            }
            if (!qMap.isEmpty()) {
                String inSql = "SELECT id,question_id,text,correct FROM answer_options " +
                        "WHERE question_id = ANY(?) ORDER BY id";
                try (PreparedStatement ps = c.prepareStatement(inSql)) {
                    Array arr = c.createArrayOf("bigint", qMap.keySet().toArray());
                    ps.setArray(1, arr);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            AnswerOption o = AnswerOption.builder()
                                    .id(rs.getLong(1)).questionId(rs.getLong(2))
                                    .text(rs.getString(3)).correct(rs.getBoolean(4)).build();
                            qMap.get(o.getQuestionId()).getOptions().add(o);
                        }
                    }
                }
            }
            return Optional.of(t);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Test create(Test t) {
        try (Connection c = ConnectionPool.getInstance().ds().getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO tests(subject_id,title,description) VALUES (?,?,?) RETURNING id")) {
                ps.setLong(1, t.getSubjectId());
                ps.setString(2, t.getTitle());
                ps.setString(3, t.getDescription());
                try (ResultSet rs = ps.executeQuery()) { rs.next(); t.setId(rs.getLong(1)); }
            }
            if (t.getQuestions() != null) {
                for (Question q : t.getQuestions()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO questions(test_id,text,multi) VALUES (?,?,?) RETURNING id")) {
                        ps.setLong(1, t.getId());
                        ps.setString(2, q.getText());
                        ps.setBoolean(3, q.isMulti());
                        try (ResultSet rs = ps.executeQuery()) { rs.next(); q.setId(rs.getLong(1)); }
                    }
                    if (q.getOptions() != null) {
                        try (PreparedStatement ps = c.prepareStatement(
                                "INSERT INTO answer_options(question_id,text,correct) VALUES (?,?,?)")) {
                            for (AnswerOption o : q.getOptions()) {
                                ps.setLong(1, q.getId());
                                ps.setString(2, o.getText());
                                ps.setBoolean(3, o.isCorrect());
                                ps.addBatch();
                            }
                            ps.executeBatch();
                        }
                    }
                }
            }
            c.commit();
            return t;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
