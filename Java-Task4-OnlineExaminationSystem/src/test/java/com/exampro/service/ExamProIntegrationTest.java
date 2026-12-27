package com.exampro.service;

import com.exampro.config.DatabaseConfig;
import com.exampro.model.*;
import com.exampro.util.SessionManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExamProIntegrationTest {

    private AuthenticationService authService;
    private UserService userService;
    private ExamService examService;
    private ExaminationService examinationService;
    private ResultService resultService;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        String testUrl = System.getProperty("exampro.test.db.url",
                "jdbc:mysql://localhost:3306/exampro_test_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true");
        DatabaseConfig.overrideConnection(testUrl, "exampro", "ExamPro@2026");
        DatabaseConfig.initializeDatabase();
    }

    @BeforeEach
    void cleanTables() throws SQLException {
        SessionManager.logout();
        try (Connection conn = DatabaseConfig.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            stmt.execute("TRUNCATE TABLE exam_results");
            stmt.execute("TRUNCATE TABLE student_answers");
            stmt.execute("TRUNCATE TABLE exam_attempts");
            stmt.execute("TRUNCATE TABLE options");
            stmt.execute("TRUNCATE TABLE questions");
            stmt.execute("TRUNCATE TABLE exams");
            stmt.execute("TRUNCATE TABLE users");
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
        authService = new AuthenticationService();
        userService = new UserService();
        examService = new ExamService();
        examinationService = new ExaminationService();
        resultService = new ResultService();
    }

    @Test
    void registrationAndLogin_validatesDuplicatesAndPasswords() {
        User registered = authService.registerStudent(
                "Priya Nair", "priya@example.com", "priya_nair",
                "Pass@1234", "Pass@1234", "+91-9988776655"
        );
        assertNotNull(registered.getId());
        assertEquals(User.Role.STUDENT, registered.getRole());
        assertNotEquals("Pass@1234", registered.getPasswordHash());

        // Duplicate username
        assertThrows(ServiceException.class, () -> authService.registerStudent(
                "Another User", "other@example.com", "priya_nair",
                "Pass@1234", "Pass@1234", null
        ));

        // Duplicate email
        assertThrows(ServiceException.class, () -> authService.registerStudent(
                "Another User", "PRIYA@example.com", "priya_2",
                "Pass@1234", "Pass@1234", null
        ));

        // Login with username
        User loggedIn = authService.login("priya_nair", "Pass@1234");
        assertEquals(registered.getId(), loggedIn.getId());
        assertTrue(SessionManager.isStudent());

        // Login with email
        authService.logout();
        User loggedInByEmail = authService.login("priya@example.com", "Pass@1234");
        assertEquals(registered.getId(), loggedInByEmail.getId());

        // Wrong password
        assertThrows(ServiceException.class, () -> authService.login("priya_nair", "Wrong@1234"));
    }

    @Test
    void fullExaminationWorkflow_evaluatesAndPersistsHistory() {
        User student = authService.registerStudent(
                "Rohan Verma", "rohan@example.com", "rohan_v",
                "Rohan@2026", "Rohan@2026", null
        );

        Exam exam = new Exam();
        exam.setTitle("Java Concurrency Quiz");
        exam.setSubject("Java");
        exam.setDurationMinutes(10);
        exam.setPassingMarks(4);
        exam.setMaxAttempts(1);
        exam.setStatus(Exam.Status.DRAFT);
        exam = examService.createExam(exam);

        final Long examId = exam.getId();
        // Cannot publish without questions
        assertThrows(ServiceException.class, () -> examService.publishExam(examId));

        Question q1 = new Question();
        q1.setExamId(examId);
        q1.setOrderIndex(1);
        q1.setMarks(3);
        q1.setQuestionText("Which interface represents a task returning a result?");
        q1.setOptions(Arrays.asList(
                new Option("A", "Runnable", false),
                new Option("B", "Callable", true),
                new Option("C", "Comparable", false),
                new Option("D", "Serializable", false)
        ));
        q1 = examService.saveQuestion(q1);

        Question q2 = new Question();
        q2.setExamId(examId);
        q2.setOrderIndex(2);
        q2.setMarks(3);
        q2.setQuestionText("Which keyword ensures visibility of shared variables across threads?");
        q2.setOptions(Arrays.asList(
                new Option("A", "volatile", true),
                new Option("B", "transient", false),
                new Option("C", "native", false),
                new Option("D", "strictfp", false)
        ));
        q2 = examService.saveQuestion(q2);

        // Publish now succeeds and totalMarks == 6
        examService.publishExam(examId);
        Exam refreshedExam = examService.getExamById(examId);
        assertEquals(Exam.Status.PUBLISHED, refreshedExam.getStatus());
        assertEquals(6, refreshedExam.getTotalMarks());
        assertEquals(2, refreshedExam.getQuestionCount());

        // Start attempt
        ExamAttempt attempt = examinationService.startOrResumeAttempt(student.getId(), examId);
        assertEquals(600, attempt.getTimeRemainingSeconds());

        // Resuming returns the same IN_PROGRESS attempt
        ExamAttempt resumed = examinationService.startOrResumeAttempt(student.getId(), examId);
        assertEquals(attempt.getId(), resumed.getId());

        // Answer Q1 correctly (option B), Q2 wrongly (option B)
        Long q1CorrectOptId = q1.getOptions().get(1).getId();
        Long q2WrongOptId = q2.getOptions().get(1).getId();
        examinationService.saveAnswer(attempt.getId(), q1.getId(), q1CorrectOptId, false);
        examinationService.saveAnswer(attempt.getId(), q2.getId(), q2WrongOptId, true);

        // Update Q2 to correct answer (option A)
        Long q2CorrectOptId = q2.getOptions().get(0).getId();
        examinationService.saveAnswer(attempt.getId(), q2.getId(), q2CorrectOptId, false);

        // Submit and verify evaluation
        ExamResult result = examinationService.submitAttempt(attempt.getId(), false, 450);
        assertEquals(2, result.getTotalQuestions());
        assertEquals(2, result.getAttemptedQuestions());
        assertEquals(2, result.getCorrectAnswers());
        assertEquals(0, result.getWrongAnswers());
        assertEquals(6, result.getScore());
        assertEquals(6, result.getTotalMarks());
        assertEquals(0, new BigDecimal("100.00").compareTo(result.getPercentage()));
        assertTrue(result.isPassed());

        // Max attempts (1) enforced
        assertThrows(ServiceException.class, () -> examinationService.startOrResumeAttempt(student.getId(), examId));

        // History contains 1 result
        List<ExamResult> history = resultService.getStudentHistory(student.getId());
        assertEquals(1, history.size());
        assertEquals("Java Concurrency Quiz", history.get(0).getExamTitle());

        // Profile update and password change
        userService.updateProfile(student.getId(), "Rohan K. Verma", "rohan.k@example.com", "+91-9000011111");
        userService.changePassword(student.getId(), "Rohan@2026", "NewPass@2026", "NewPass@2026");
        authService.logout();
        assertNotNull(authService.login("rohan_v", "NewPass@2026"));
    }
}
