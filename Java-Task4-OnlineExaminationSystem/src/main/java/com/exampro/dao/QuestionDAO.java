package com.exampro.dao;

import com.exampro.config.DatabaseConfig;
import com.exampro.model.Option;
import com.exampro.model.Question;

import java.sql.*;
import java.util.*;

public class QuestionDAO {

    private final ExamDAO examDAO = new ExamDAO();

    public Question createQuestionWithOptions(Question question) throws SQLException {
        String insertQ = "INSERT INTO questions (exam_id, question_text, marks, order_index, explanation) VALUES (?, ?, ?, ?, ?)";
        String insertOpt = "INSERT INTO options (question_id, option_label, option_text, is_correct) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psQ = conn.prepareStatement(insertQ, Statement.RETURN_GENERATED_KEYS)) {
                psQ.setLong(1, question.getExamId());
                psQ.setString(2, question.getQuestionText().trim());
                psQ.setInt(3, question.getMarks());
                psQ.setInt(4, question.getOrderIndex());
                psQ.setString(5, question.getExplanation());
                psQ.executeUpdate();

                try (ResultSet keys = psQ.getGeneratedKeys()) {
                    if (keys.next()) {
                        question.setId(keys.getLong(1));
                    }
                }
            }

            try (PreparedStatement psO = conn.prepareStatement(insertOpt, Statement.RETURN_GENERATED_KEYS)) {
                for (Option opt : question.getOptions()) {
                    psO.setLong(1, question.getId());
                    psO.setString(2, opt.getOptionLabel());
                    psO.setString(3, opt.getOptionText().trim());
                    psO.setBoolean(4, opt.isCorrect());
                    psO.executeUpdate();
                    try (ResultSet keys = psO.getGeneratedKeys()) {
                        if (keys.next()) {
                            opt.setId(keys.getLong(1));
                        }
                    }
                    opt.setQuestionId(question.getId());
                }
            }

            examDAO.recalculateTotalMarks(conn, question.getExamId());
            conn.commit();
            return question;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void updateQuestionWithOptions(Question question) throws SQLException {
        String updateQ = "UPDATE questions SET question_text = ?, marks = ?, order_index = ?, explanation = ? WHERE id = ?";
        String deleteOpts = "DELETE FROM options WHERE question_id = ?";
        String insertOpt = "INSERT INTO options (question_id, option_label, option_text, is_correct) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psQ = conn.prepareStatement(updateQ)) {
                psQ.setString(1, question.getQuestionText().trim());
                psQ.setInt(2, question.getMarks());
                psQ.setInt(3, question.getOrderIndex());
                psQ.setString(4, question.getExplanation());
                psQ.setLong(5, question.getId());
                psQ.executeUpdate();
            }

            try (PreparedStatement psDel = conn.prepareStatement(deleteOpts)) {
                psDel.setLong(1, question.getId());
                psDel.executeUpdate();
            }

            try (PreparedStatement psO = conn.prepareStatement(insertOpt, Statement.RETURN_GENERATED_KEYS)) {
                for (Option opt : question.getOptions()) {
                    psO.setLong(1, question.getId());
                    psO.setString(2, opt.getOptionLabel());
                    psO.setString(3, opt.getOptionText().trim());
                    psO.setBoolean(4, opt.isCorrect());
                    psO.executeUpdate();
                    try (ResultSet keys = psO.getGeneratedKeys()) {
                        if (keys.next()) {
                            opt.setId(keys.getLong(1));
                        }
                    }
                    opt.setQuestionId(question.getId());
                }
            }

            examDAO.recalculateTotalMarks(conn, question.getExamId());
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public void deleteQuestion(Long questionId, Long examId) throws SQLException {
        String deleteQ = "DELETE FROM questions WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(deleteQ)) {
                ps.setLong(1, questionId);
                ps.executeUpdate();
            }

            examDAO.recalculateTotalMarks(conn, examId);
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<Question> findByExamId(Long examId) throws SQLException {
        String sqlQ = "SELECT * FROM questions WHERE exam_id = ? ORDER BY order_index ASC, id ASC";
        String sqlO = "SELECT o.* FROM options o INNER JOIN questions q ON o.question_id = q.id " +
                "WHERE q.exam_id = ? ORDER BY o.question_id ASC, o.option_label ASC, o.id ASC";

        Map<Long, Question> questionMap = new LinkedHashMap<>();
        try (Connection conn = DatabaseConfig.getConnection()) {
            try (PreparedStatement psQ = conn.prepareStatement(sqlQ)) {
                psQ.setLong(1, examId);
                try (ResultSet rs = psQ.executeQuery()) {
                    while (rs.next()) {
                        Question q = mapQuestion(rs);
                        questionMap.put(q.getId(), q);
                    }
                }
            }

            if (!questionMap.isEmpty()) {
                try (PreparedStatement psO = conn.prepareStatement(sqlO)) {
                    psO.setLong(1, examId);
                    try (ResultSet rs = psO.executeQuery()) {
                        while (rs.next()) {
                            Option opt = mapOption(rs);
                            Question q = questionMap.get(opt.getQuestionId());
                            if (q != null) {
                                q.getOptions().add(opt);
                            }
                        }
                    }
                }
            }
        }
        return new ArrayList<>(questionMap.values());
    }

    public Optional<Question> findById(Long questionId) throws SQLException {
        String sqlQ = "SELECT * FROM questions WHERE id = ?";
        String sqlO = "SELECT * FROM options WHERE question_id = ? ORDER BY option_label ASC, id ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement psQ = conn.prepareStatement(sqlQ)) {
            psQ.setLong(1, questionId);
            try (ResultSet rs = psQ.executeQuery()) {
                if (rs.next()) {
                    Question q = mapQuestion(rs);
                    try (PreparedStatement psO = conn.prepareStatement(sqlO)) {
                        psO.setLong(1, questionId);
                        try (ResultSet rsO = psO.executeQuery()) {
                            while (rsO.next()) {
                                q.getOptions().add(mapOption(rsO));
                            }
                        }
                    }
                    return Optional.of(q);
                }
            }
        }
        return Optional.empty();
    }

    private Question mapQuestion(ResultSet rs) throws SQLException {
        Question q = new Question();
        q.setId(rs.getLong("id"));
        q.setExamId(rs.getLong("exam_id"));
        q.setQuestionText(rs.getString("question_text"));
        q.setMarks(rs.getInt("marks"));
        q.setOrderIndex(rs.getInt("order_index"));
        q.setExplanation(rs.getString("explanation"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            q.setCreatedAt(created.toLocalDateTime());
        }
        return q;
    }

    private Option mapOption(ResultSet rs) throws SQLException {
        Option opt = new Option();
        opt.setId(rs.getLong("id"));
        opt.setQuestionId(rs.getLong("question_id"));
        opt.setOptionLabel(rs.getString("option_label"));
        opt.setOptionText(rs.getString("option_text"));
        opt.setCorrect(rs.getBoolean("is_correct"));
        return opt;
    }
}
