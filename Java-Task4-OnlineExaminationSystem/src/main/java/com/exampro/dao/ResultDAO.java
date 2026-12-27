package com.exampro.dao;

import com.exampro.config.DatabaseConfig;
import com.exampro.model.ExamResult;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResultDAO {

    public ExamResult saveResult(Connection conn, ExamResult result) throws SQLException {
        String sql = "INSERT INTO exam_results " +
                "(attempt_id, exam_id, student_id, total_questions, attempted_questions, " +
                "correct_answers, wrong_answers, score, total_marks, percentage, passed) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, result.getAttemptId());
            ps.setLong(2, result.getExamId());
            ps.setLong(3, result.getStudentId());
            ps.setInt(4, result.getTotalQuestions());
            ps.setInt(5, result.getAttemptedQuestions());
            ps.setInt(6, result.getCorrectAnswers());
            ps.setInt(7, result.getWrongAnswers());
            ps.setInt(8, result.getScore());
            ps.setInt(9, result.getTotalMarks());
            ps.setBigDecimal(10, result.getPercentage());
            ps.setBoolean(11, result.isPassed());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    result.setId(keys.getLong(1));
                }
            }
            return result;
        }
    }

    public Optional<ExamResult> findByAttemptId(Long attemptId) throws SQLException {
        String sql = baseSelectSql() + "WHERE r.attempt_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<ExamResult> findByStudentId(Long studentId) throws SQLException {
        String sql = baseSelectSql() + "WHERE r.student_id = ? ORDER BY r.evaluated_at DESC";
        List<ExamResult> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<ExamResult> findAllResults() throws SQLException {
        String sql = baseSelectSql() + "ORDER BY r.evaluated_at DESC";
        List<ExamResult> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<ExamResult> findByExamId(Long examId) throws SQLException {
        String sql = baseSelectSql() + "WHERE r.exam_id = ? ORDER BY r.evaluated_at DESC";
        List<ExamResult> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private String baseSelectSql() {
        return "SELECT r.*, e.title AS exam_title, e.subject AS subject, " +
                "u.full_name AS student_name, u.username AS student_username, " +
                "a.status AS attempt_status, a.started_at, a.submitted_at " +
                "FROM exam_results r " +
                "INNER JOIN exams e ON r.exam_id = e.id " +
                "INNER JOIN users u ON r.student_id = u.id " +
                "INNER JOIN exam_attempts a ON r.attempt_id = a.id ";
    }

    private ExamResult mapRow(ResultSet rs) throws SQLException {
        ExamResult r = new ExamResult();
        r.setId(rs.getLong("id"));
        r.setAttemptId(rs.getLong("attempt_id"));
        r.setExamId(rs.getLong("exam_id"));
        r.setStudentId(rs.getLong("student_id"));
        r.setTotalQuestions(rs.getInt("total_questions"));
        r.setAttemptedQuestions(rs.getInt("attempted_questions"));
        r.setCorrectAnswers(rs.getInt("correct_answers"));
        r.setWrongAnswers(rs.getInt("wrong_answers"));
        r.setScore(rs.getInt("score"));
        r.setTotalMarks(rs.getInt("total_marks"));
        r.setPercentage(rs.getBigDecimal("percentage"));
        r.setPassed(rs.getBoolean("passed"));
        Timestamp evaluated = rs.getTimestamp("evaluated_at");
        if (evaluated != null) {
            r.setEvaluatedAt(evaluated.toLocalDateTime());
        }
        r.setExamTitle(rs.getString("exam_title"));
        r.setSubject(rs.getString("subject"));
        r.setStudentName(rs.getString("student_name"));
        r.setStudentUsername(rs.getString("student_username"));
        r.setAttemptStatus(rs.getString("attempt_status"));
        Timestamp started = rs.getTimestamp("started_at");
        if (started != null) {
            r.setStartedAt(started.toLocalDateTime());
        }
        Timestamp submitted = rs.getTimestamp("submitted_at");
        if (submitted != null) {
            r.setSubmittedAt(submitted.toLocalDateTime());
        }
        return r;
    }
}
