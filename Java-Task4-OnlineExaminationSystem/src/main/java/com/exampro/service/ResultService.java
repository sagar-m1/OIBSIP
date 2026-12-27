package com.exampro.service;

import com.exampro.dao.ResultDAO;
import com.exampro.model.ExamResult;

import java.sql.SQLException;
import java.util.List;

public class ResultService {

    private final ResultDAO resultDAO;

    public ResultService() {
        this.resultDAO = new ResultDAO();
    }

    public ExamResult getResultByAttemptId(Long attemptId) {
        try {
            return resultDAO.findByAttemptId(attemptId)
                    .orElseThrow(() -> new ServiceException("Result not found for attempt ID: " + attemptId));
        } catch (SQLException e) {
            throw new ServiceException("Failed to load result: " + e.getMessage(), e);
        }
    }

    public List<ExamResult> getStudentHistory(Long studentId) {
        try {
            return resultDAO.findByStudentId(studentId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to load examination history: " + e.getMessage(), e);
        }
    }

    public List<ExamResult> getAllResults() {
        try {
            return resultDAO.findAllResults();
        } catch (SQLException e) {
            throw new ServiceException("Failed to load all results: " + e.getMessage(), e);
        }
    }

    public List<ExamResult> getResultsByExam(Long examId) {
        try {
            return resultDAO.findByExamId(examId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to load exam results: " + e.getMessage(), e);
        }
    }
}
