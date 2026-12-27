package com.exampro.service;

import com.exampro.config.DatabaseConfig;
import com.exampro.dao.AttemptDAO;
import com.exampro.dao.ExamDAO;
import com.exampro.dao.QuestionDAO;
import com.exampro.dao.ResultDAO;
import com.exampro.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ExaminationService {

    private final ExamDAO examDAO;
    private final QuestionDAO questionDAO;
    private final AttemptDAO attemptDAO;
    private final ResultDAO resultDAO;

    public ExaminationService() {
        this.examDAO = new ExamDAO();
        this.questionDAO = new QuestionDAO();
        this.attemptDAO = new AttemptDAO();
        this.resultDAO = new ResultDAO();
    }

    public ExamAttempt startOrResumeAttempt(Long studentId, Long examId) {
        try {
            Exam exam = examDAO.findById(examId)
                    .orElseThrow(() -> new ServiceException("Exam not found."));

            if (exam.getStatus() != Exam.Status.PUBLISHED) {
                throw new ServiceException("This exam is not currently published.");
            }
            if (exam.getQuestionCount() <= 0) {
                throw new ServiceException("This exam has no questions configured.");
            }

            Optional<ExamAttempt> inProgress = attemptDAO.findInProgressAttempt(studentId, examId);
            if (inProgress.isPresent()) {
                return inProgress.get();
            }

            int completedCount = attemptDAO.countCompletedAttempts(studentId, examId);
            if (completedCount >= exam.getMaxAttempts()) {
                throw new ServiceException("You have reached the maximum allowed attempts (" +
                        exam.getMaxAttempts() + ") for this exam.");
            }

            ExamAttempt attempt = new ExamAttempt();
            attempt.setExamId(examId);
            attempt.setStudentId(studentId);
            attempt.setStatus(ExamAttempt.Status.IN_PROGRESS);
            attempt.setTimeRemainingSeconds(exam.getDurationMinutes() * 60);

            return attemptDAO.createAttempt(attempt);
        } catch (SQLException e) {
            throw new ServiceException("Failed to start examination: " + e.getMessage(), e);
        }
    }

    public void saveAnswer(Long attemptId, Long questionId, Long selectedOptionId, boolean markedForReview) {
        try {
            StudentAnswer answer = new StudentAnswer();
            answer.setAttemptId(attemptId);
            answer.setQuestionId(questionId);
            answer.setSelectedOptionId(selectedOptionId);
            answer.setMarkedForReview(markedForReview);
            attemptDAO.saveOrUpdateAnswer(answer);
        } catch (SQLException e) {
            throw new ServiceException("Failed to save answer: " + e.getMessage(), e);
        }
    }

    public void updateTimeRemaining(Long attemptId, int timeRemainingSeconds) {
        try {
            attemptDAO.updateTimeRemaining(attemptId, timeRemainingSeconds);
        } catch (SQLException e) {
            // Non-fatal during timer tick; log silently
        }
    }

    public Map<Long, StudentAnswer> getAttemptAnswers(Long attemptId) {
        try {
            return attemptDAO.findAnswersByAttemptId(attemptId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to load saved answers: " + e.getMessage(), e);
        }
    }

    public int getCompletedAttemptCount(Long studentId, Long examId) {
        try {
            return attemptDAO.countCompletedAttempts(studentId, examId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to count attempts: " + e.getMessage(), e);
        }
    }

    public ExamResult submitAttempt(Long attemptId, boolean timedOut, int timeRemainingSeconds) {
        Connection conn = null;
        try {
            ExamAttempt attempt = attemptDAO.findById(attemptId)
                    .orElseThrow(() -> new ServiceException("Exam attempt not found."));

            if (attempt.getStatus() != ExamAttempt.Status.IN_PROGRESS) {
                return resultDAO.findByAttemptId(attemptId)
                        .orElseThrow(() -> new ServiceException("This exam attempt has already been submitted."));
            }

            Exam exam = examDAO.findById(attempt.getExamId())
                    .orElseThrow(() -> new ServiceException("Exam not found."));
            List<Question> questions = questionDAO.findByExamId(exam.getId());
            Map<Long, StudentAnswer> answers = attemptDAO.findAnswersByAttemptId(attemptId);

            ExamResult result = evaluate(attempt, exam, questions, answers);

            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            ExamAttempt.Status finalStatus = timedOut ? ExamAttempt.Status.TIMED_OUT : ExamAttempt.Status.SUBMITTED;
            attemptDAO.completeAttempt(conn, attemptId, finalStatus, timeRemainingSeconds);
            resultDAO.saveResult(conn, result);

            conn.commit();

            return resultDAO.findByAttemptId(attemptId).orElse(result);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new ServiceException("Failed to submit and evaluate exam: " + e.getMessage(), e);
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

    private ExamResult evaluate(ExamAttempt attempt, Exam exam, List<Question> questions,
                                Map<Long, StudentAnswer> answers) {
        int totalQuestions = questions.size();
        int attemptedQuestions = 0;
        int correctAnswers = 0;
        int wrongAnswers = 0;
        int score = 0;
        int totalMarks = 0;

        for (Question q : questions) {
            totalMarks += q.getMarks();
            StudentAnswer ans = answers.get(q.getId());
            if (ans != null && ans.getSelectedOptionId() != null) {
                attemptedQuestions++;
                boolean isCorrect = q.getOptions().stream()
                        .anyMatch(opt -> opt.getId().equals(ans.getSelectedOptionId()) && opt.isCorrect());
                if (isCorrect) {
                    correctAnswers++;
                    score += q.getMarks();
                } else {
                    wrongAnswers++;
                }
            }
        }

        BigDecimal percentage = totalMarks > 0
                ? BigDecimal.valueOf(score)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalMarks), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        boolean passed = score >= exam.getPassingMarks();

        ExamResult result = new ExamResult();
        result.setAttemptId(attempt.getId());
        result.setExamId(exam.getId());
        result.setStudentId(attempt.getStudentId());
        result.setTotalQuestions(totalQuestions);
        result.setAttemptedQuestions(attemptedQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setWrongAnswers(wrongAnswers);
        result.setScore(score);
        result.setTotalMarks(totalMarks);
        result.setPercentage(percentage);
        result.setPassed(passed);
        return result;
    }
}
