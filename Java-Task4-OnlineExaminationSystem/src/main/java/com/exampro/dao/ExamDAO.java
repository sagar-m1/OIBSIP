package com.exampro.dao;

import com.exampro.config.DatabaseConfig;
import com.exampro.model.Exam;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExamDAO {

    public Exam create(Exam exam) throws SQLException {
        String sql = "INSERT INTO exams (title, description, subject, duration_minutes, total_marks, passing_marks, max_attempts, status, created_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exam.getTitle().trim());
            ps.setString(2, exam.getDescription());
            ps.setString(3, exam.getSubject().trim());
            ps.setInt(4, exam.getDurationMinutes());
            ps.setInt(5, exam.getTotalMarks());
            ps.setInt(6, exam.getPassingMarks());
            ps.setInt(7, exam.getMaxAttempts());
            ps.setString(8, exam.getStatus().name());
            if (exam.getCreatedBy() != null) {
                ps.setLong(9, exam.getCreatedBy());
            } else {
                ps.setNull(9, Types.BIGINT);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    exam.setId(keys.getLong(1));
                }
            }
            return findById(exam.getId()).orElse(exam);
        }
    }

    public void update(Exam exam) throws SQLException {
        String sql = "UPDATE exams SET title = ?, description = ?, subject = ?, duration_minutes = ?, " +
                "passing_marks = ?, max_attempts = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exam.getTitle().trim());
            ps.setString(2, exam.getDescription());
            ps.setString(3, exam.getSubject().trim());
            ps.setInt(4, exam.getDurationMinutes());
            ps.setInt(5, exam.getPassingMarks());
            ps.setInt(6, exam.getMaxAttempts());
            ps.setString(7, exam.getStatus().name());
            ps.setLong(8, exam.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(Long examId, Exam.Status status) throws SQLException {
        String sql = "UPDATE exams SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, examId);
            ps.executeUpdate();
        }
    }

    public void recalculateTotalMarks(Connection conn, Long examId) throws SQLException {
        String sql = "UPDATE exams SET total_marks = COALESCE((SELECT SUM(marks) FROM questions WHERE exam_id = ?), 0) WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, examId);
            ps.setLong(2, examId);
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM exams WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public Optional<Exam> findById(Long id) throws SQLException {
        String sql = "SELECT e.*, COUNT(q.id) AS question_count " +
                "FROM exams e LEFT JOIN questions q ON e.id = q.exam_id " +
                "WHERE e.id = ? GROUP BY e.id";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Exam> findAll() throws SQLException {
        String sql = "SELECT e.*, COUNT(q.id) AS question_count " +
                "FROM exams e LEFT JOIN questions q ON e.id = q.exam_id " +
                "GROUP BY e.id ORDER BY e.created_at DESC";
        List<Exam> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Exam> findPublishedExams() throws SQLException {
        String sql = "SELECT e.*, COUNT(q.id) AS question_count " +
                "FROM exams e LEFT JOIN questions q ON e.id = q.exam_id " +
                "WHERE e.status = 'PUBLISHED' " +
                "GROUP BY e.id HAVING question_count > 0 ORDER BY e.created_at DESC";
        List<Exam> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Exam mapRow(ResultSet rs) throws SQLException {
        Exam exam = new Exam();
        exam.setId(rs.getLong("id"));
        exam.setTitle(rs.getString("title"));
        exam.setDescription(rs.getString("description"));
        exam.setSubject(rs.getString("subject"));
        exam.setDurationMinutes(rs.getInt("duration_minutes"));
        exam.setTotalMarks(rs.getInt("total_marks"));
        exam.setPassingMarks(rs.getInt("passing_marks"));
        exam.setMaxAttempts(rs.getInt("max_attempts"));
        exam.setStatus(Exam.Status.valueOf(rs.getString("status")));
        long createdBy = rs.getLong("created_by");
        if (!rs.wasNull()) {
            exam.setCreatedBy(createdBy);
        }
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            exam.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            exam.setUpdatedAt(updated.toLocalDateTime());
        }
        exam.setQuestionCount(rs.getInt("question_count"));
        return exam;
    }
}
