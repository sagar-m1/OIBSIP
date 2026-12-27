package com.exampro.dao;

import com.exampro.config.DatabaseConfig;
import com.exampro.model.ExamAttempt;
import com.exampro.model.StudentAnswer;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AttemptDAO {

    public ExamAttempt createAttempt(ExamAttempt attempt) throws SQLException {
        String sql = "INSERT INTO exam_attempts (exam_id, student_id, status, time_remaining_seconds) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, attempt.getExamId());
            ps.setLong(2, attempt.getStudentId());
            ps.setString(3, attempt.getStatus().name());
            ps.setInt(4, attempt.getTimeRemainingSeconds());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    attempt.setId(keys.getLong(1));
                }
            }
            return findById(attempt.getId()).orElse(attempt);
        }
    }

    public Optional<ExamAttempt> findById(Long attemptId) throws SQLException {
        String sql = "SELECT * FROM exam_attempts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapAttempt(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<ExamAttempt> findInProgressAttempt(Long studentId, Long examId) throws SQLException {
        String sql = "SELECT * FROM exam_attempts WHERE student_id = ? AND exam_id = ? AND status = 'IN_PROGRESS' " +
                "ORDER BY started_at DESC LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, examId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapAttempt(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int countCompletedAttempts(Long studentId, Long examId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exam_attempts WHERE student_id = ? AND exam_id = ? AND status IN ('SUBMITTED', 'TIMED_OUT')";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, examId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void updateTimeRemaining(Long attemptId, int timeRemainingSeconds) throws SQLException {
        String sql = "UPDATE exam_attempts SET time_remaining_seconds = ? WHERE id = ? AND status = 'IN_PROGRESS'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(0, timeRemainingSeconds));
            ps.setLong(2, attemptId);
            ps.executeUpdate();
        }
    }

    public void saveOrUpdateAnswer(StudentAnswer answer) throws SQLException {
        String sql = "INSERT INTO student_answers (attempt_id, question_id, selected_option_id, is_marked_for_review) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE selected_option_id = VALUES(selected_option_id), " +
                "is_marked_for_review = VALUES(is_marked_for_review), answered_at = CURRENT_TIMESTAMP";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, answer.getAttemptId());
            ps.setLong(2, answer.getQuestionId());
            if (answer.getSelectedOptionId() != null) {
                ps.setLong(3, answer.getSelectedOptionId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }
            ps.setBoolean(4, answer.isMarkedForReview());
            ps.executeUpdate();
        }
    }

    public Map<Long, StudentAnswer> findAnswersByAttemptId(Long attemptId) throws SQLException {
        String sql = "SELECT * FROM student_answers WHERE attempt_id = ?";
        Map<Long, StudentAnswer> map = new HashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentAnswer ans = mapAnswer(rs);
                    map.put(ans.getQuestionId(), ans);
                }
            }
        }
        return map;
    }

    public void completeAttempt(Connection conn, Long attemptId, ExamAttempt.Status status, int timeRemainingSeconds)
            throws SQLException {
        String sql = "UPDATE exam_attempts SET status = ?, submitted_at = CURRENT_TIMESTAMP, time_remaining_seconds = ? " +
                "WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, Math.max(0, timeRemainingSeconds));
            ps.setLong(3, attemptId);
            ps.executeUpdate();
        }
    }

    private ExamAttempt mapAttempt(ResultSet rs) throws SQLException {
        ExamAttempt attempt = new ExamAttempt();
        attempt.setId(rs.getLong("id"));
        attempt.setExamId(rs.getLong("exam_id"));
        attempt.setStudentId(rs.getLong("student_id"));
        Timestamp started = rs.getTimestamp("started_at");
        if (started != null) {
            attempt.setStartedAt(started.toLocalDateTime());
        }
        Timestamp submitted = rs.getTimestamp("submitted_at");
        if (submitted != null) {
            attempt.setSubmittedAt(submitted.toLocalDateTime());
        }
        attempt.setStatus(ExamAttempt.Status.valueOf(rs.getString("status")));
        attempt.setTimeRemainingSeconds(rs.getInt("time_remaining_seconds"));
        return attempt;
    }

    private StudentAnswer mapAnswer(ResultSet rs) throws SQLException {
        StudentAnswer ans = new StudentAnswer();
        ans.setId(rs.getLong("id"));
        ans.setAttemptId(rs.getLong("attempt_id"));
        ans.setQuestionId(rs.getLong("question_id"));
        long optId = rs.getLong("selected_option_id");
        if (!rs.wasNull()) {
            ans.setSelectedOptionId(optId);
        }
        ans.setMarkedForReview(rs.getBoolean("is_marked_for_review"));
        Timestamp answered = rs.getTimestamp("answered_at");
        if (answered != null) {
            ans.setAnsweredAt(answered.toLocalDateTime());
        }
        return ans;
    }
}
