package com.exampro.service;

import com.exampro.dao.ExamDAO;
import com.exampro.dao.QuestionDAO;
import com.exampro.model.Exam;
import com.exampro.model.Option;
import com.exampro.model.Question;
import com.exampro.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class ExamService {

    private final ExamDAO examDAO;
    private final QuestionDAO questionDAO;

    public ExamService() {
        this.examDAO = new ExamDAO();
        this.questionDAO = new QuestionDAO();
    }

    public Exam createExam(Exam exam) {
        validateExam(exam);
        try {
            return examDAO.create(exam);
        } catch (SQLException e) {
            throw new ServiceException("Failed to create exam: " + e.getMessage(), e);
        }
    }

    public void updateExam(Exam exam) {
        if (exam.getId() == null) {
            throw new ServiceException("Exam ID is required for update.");
        }
        validateExam(exam);
        try {
            if (exam.getStatus() == Exam.Status.PUBLISHED) {
                Exam existing = examDAO.findById(exam.getId())
                        .orElseThrow(() -> new ServiceException("Exam not found."));
                if (existing.getQuestionCount() <= 0) {
                    throw new ServiceException("Cannot publish an exam without at least one question.");
                }
                if (exam.getPassingMarks() > existing.getTotalMarks()) {
                    throw new ServiceException("Passing marks (" + exam.getPassingMarks() +
                            ") cannot exceed total marks (" + existing.getTotalMarks() + ").");
                }
            }
            examDAO.update(exam);
        } catch (SQLException e) {
            throw new ServiceException("Failed to update exam: " + e.getMessage(), e);
        }
    }

    public void publishExam(Long examId) {
        try {
            Exam exam = examDAO.findById(examId)
                    .orElseThrow(() -> new ServiceException("Exam not found."));
            if (exam.getQuestionCount() <= 0) {
                throw new ServiceException("Cannot publish an exam with zero questions. Add questions first.");
            }
            if (exam.getPassingMarks() > exam.getTotalMarks()) {
                throw new ServiceException("Passing marks cannot exceed total marks (" + exam.getTotalMarks() + ").");
            }
            examDAO.updateStatus(examId, Exam.Status.PUBLISHED);
        } catch (SQLException e) {
            throw new ServiceException("Failed to publish exam: " + e.getMessage(), e);
        }
    }

    public void archiveExam(Long examId) {
        try {
            examDAO.updateStatus(examId, Exam.Status.ARCHIVED);
        } catch (SQLException e) {
            throw new ServiceException("Failed to archive exam: " + e.getMessage(), e);
        }
    }

    public void deleteExam(Long examId) {
        try {
            examDAO.delete(examId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to delete exam: " + e.getMessage(), e);
        }
    }

    public List<Exam> getAllExams() {
        try {
            return examDAO.findAll();
        } catch (SQLException e) {
            throw new ServiceException("Failed to load exams: " + e.getMessage(), e);
        }
    }

    public List<Exam> getPublishedExams() {
        try {
            return examDAO.findPublishedExams();
        } catch (SQLException e) {
            throw new ServiceException("Failed to load published exams: " + e.getMessage(), e);
        }
    }

    public Exam getExamById(Long examId) {
        try {
            return examDAO.findById(examId)
                    .orElseThrow(() -> new ServiceException("Exam not found."));
        } catch (SQLException e) {
            throw new ServiceException("Failed to load exam: " + e.getMessage(), e);
        }
    }

    public List<Question> getQuestionsForExam(Long examId) {
        try {
            return questionDAO.findByExamId(examId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to load questions: " + e.getMessage(), e);
        }
    }

    public Question saveQuestion(Question question) {
        validateQuestion(question);
        try {
            if (question.getId() == null) {
                return questionDAO.createQuestionWithOptions(question);
            } else {
                questionDAO.updateQuestionWithOptions(question);
                return question;
            }
        } catch (SQLException e) {
            throw new ServiceException("Failed to save question: " + e.getMessage(), e);
        }
    }

    public void deleteQuestion(Long questionId, Long examId) {
        try {
            questionDAO.deleteQuestion(questionId, examId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to delete question: " + e.getMessage(), e);
        }
    }

    private void validateExam(Exam exam) {
        if (exam == null) {
            throw new ServiceException("Exam details are required.");
        }
        if (ValidationUtil.isBlank(exam.getTitle())) {
            throw new ServiceException("Exam title is required.");
        }
        if (ValidationUtil.isBlank(exam.getSubject())) {
            throw new ServiceException("Exam subject is required.");
        }
        if (exam.getDurationMinutes() <= 0 || exam.getDurationMinutes() > 600) {
            throw new ServiceException("Duration must be between 1 and 600 minutes.");
        }
        if (exam.getPassingMarks() < 0) {
            throw new ServiceException("Passing marks cannot be negative.");
        }
        if (exam.getMaxAttempts() <= 0 || exam.getMaxAttempts() > 100) {
            throw new ServiceException("Max attempts must be between 1 and 100.");
        }
    }

    private void validateQuestion(Question question) {
        if (question == null || question.getExamId() == null) {
            throw new ServiceException("Question must belong to an exam.");
        }
        if (ValidationUtil.isBlank(question.getQuestionText())) {
            throw new ServiceException("Question text is required.");
        }
        if (question.getMarks() <= 0) {
            throw new ServiceException("Question marks must be at least 1.");
        }
        List<Option> options = question.getOptions();
        if (options == null || options.size() < 2) {
            throw new ServiceException("At least 2 options are required.");
        }
        int correctCount = 0;
        for (Option opt : options) {
            if (ValidationUtil.isBlank(opt.getOptionText())) {
                throw new ServiceException("All option texts must be filled in.");
            }
            if (opt.isCorrect()) {
                correctCount++;
            }
        }
        if (correctCount != 1) {
            throw new ServiceException("Exactly one option must be marked as the correct answer.");
        }
    }
}
