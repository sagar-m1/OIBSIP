package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.Exam;
import com.exampro.model.ExamAttempt;
import com.exampro.model.ExamResult;
import com.exampro.model.User;
import com.exampro.service.*;
import com.exampro.util.DateTimeUtil;
import com.exampro.util.SessionManager;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final AuthenticationService authService;
    private final ExamService examService;
    private final ExaminationService examinationService;
    private final ResultService resultService;

    private JLabel lblGreeting;
    private JLabel lblAvailableCount;
    private JLabel lblCompletedCount;
    private JLabel lblAvgScore;
    private JLabel lblPassRate;

    private JTable examsTable;
    private DefaultTableModel examsModel;
    private List<Exam> publishedExams = new ArrayList<>();

    private JTable historyTable;
    private DefaultTableModel historyModel;
    private List<ExamResult> studentHistory = new ArrayList<>();

    private CardLayout cardLayout;
    private JPanel contentArea;

    public StudentDashboard() {
        this.authService = new AuthenticationService();
        this.examService = new ExamService();
        this.examinationService = new ExaminationService();
        this.resultService = new ResultService();
        initUI();
        refreshAll();
    }

    private void initUI() {
        User user = SessionManager.getCurrentUser();
        setTitle(AppConfig.APP_NAME + " - Student Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(ThemeUtil.BG_MAIN);
        main.add(createTopBar(user), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(ThemeUtil.BG_MAIN);
        contentArea.add(createAvailableExamsView(), "EXAMS");
        contentArea.add(createHistoryView(), "HISTORY");

        main.add(contentArea, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(ThemeUtil.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel appTitle = new JLabel(AppConfig.APP_NAME);
        appTitle.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 24));
        appTitle.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("STUDENT PORTAL");
        roleLbl.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 11));
        roleLbl.setForeground(new Color(96, 165, 250));
        brand.add(appTitle);
        brand.add(Box.createVerticalStrut(4));
        brand.add(roleLbl);
        brand.add(Box.createVerticalStrut(28));

        JPanel nav = new JPanel(new GridLayout(5, 1, 0, 8));
        nav.setOpaque(false);

        JButton btnExams = createNavButton("Available Exams");
        btnExams.addActionListener(e -> {
            refreshAll();
            cardLayout.show(contentArea, "EXAMS");
        });

        JButton btnHistory = createNavButton("My Exam History");
        btnHistory.addActionListener(e -> {
            refreshAll();
            cardLayout.show(contentArea, "HISTORY");
        });

        JButton btnHistoryWindow = createNavButton("History Window");
        btnHistoryWindow.addActionListener(e -> new HistoryFrame().setVisible(true));

        JButton btnProfile = createNavButton("My Profile");
        btnProfile.addActionListener(e -> new ProfileFrame(this::updateGreeting).setVisible(true));

        JButton btnLogout = createNavButton("Sign Out");
        btnLogout.setForeground(new Color(252, 165, 165));
        btnLogout.addActionListener(e -> handleLogout());

        nav.add(btnExams);
        nav.add(btnHistory);
        nav.add(btnHistoryWindow);
        nav.add(btnProfile);
        nav.add(btnLogout);

        JPanel topStack = new JPanel(new BorderLayout());
        topStack.setOpaque(false);
        topStack.add(brand, BorderLayout.NORTH);
        topStack.add(nav, BorderLayout.CENTER);

        sidebar.add(topStack, BorderLayout.NORTH);
        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(ThemeUtil.FONT_BODY_BOLD);
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(ThemeUtil.SIDEBAR_HOVER);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(11, 14, 11, 14));
        return btn;
    }

    private JPanel createTopBar(User user) {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeUtil.BORDER_COLOR),
                new EmptyBorder(14, 24, 14, 24)
        ));

        lblGreeting = new JLabel("Welcome, " + (user != null ? user.getFullName() : "Student"));
        lblGreeting.setFont(ThemeUtil.FONT_HEADING);
        lblGreeting.setForeground(ThemeUtil.TEXT_PRIMARY);

        JButton btnRefresh = ThemeUtil.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());

        top.add(lblGreeting, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);
        return top;
    }

    private JPanel createAvailableExamsView() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(ThemeUtil.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        lblAvailableCount = new JLabel("0");
        lblCompletedCount = new JLabel("0");
        lblAvgScore = new JLabel("0%");
        lblPassRate = new JLabel("0%");

        kpiRow.add(createKpiCard("Available Exams", lblAvailableCount, ThemeUtil.PRIMARY));
        kpiRow.add(createKpiCard("Completed Attempts", lblCompletedCount, ThemeUtil.TEXT_PRIMARY));
        kpiRow.add(createKpiCard("Average Score", lblAvgScore, ThemeUtil.WARNING));
        kpiRow.add(createKpiCard("Pass Rate", lblPassRate, ThemeUtil.SUCCESS));
        panel.add(kpiRow, BorderLayout.NORTH);

        // Exams Table Card
        JPanel card = ThemeUtil.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);
        JLabel title = new JLabel("Available Examinations");
        title.setFont(ThemeUtil.FONT_HEADING);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);

        JButton btnStart = ThemeUtil.createPrimaryButton("Start / Resume Selected Exam");
        btnStart.addActionListener(e -> startSelectedExam());

        cardHeader.add(title, BorderLayout.WEST);
        cardHeader.add(btnStart, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);

        String[] cols = {"Title", "Subject", "Duration", "Questions", "Total Marks", "Pass Marks", "Attempts Used"};
        examsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        examsTable = new JTable(examsModel);
        ThemeUtil.styleTable(examsTable);
        examsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        examsTable.getColumnModel().getColumn(0).setPreferredWidth(240);
        examsTable.getColumnModel().getColumn(1).setPreferredWidth(150);

        JScrollPane scroll = new JScrollPane(examsTable);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        card.add(scroll, BorderLayout.CENTER);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryView() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(ThemeUtil.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("My Examination History");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);

        JButton btnViewResult = ThemeUtil.createPrimaryButton("View Detailed Result");
        btnViewResult.addActionListener(e -> viewSelectedHistoryResult());

        header.add(title, BorderLayout.WEST);
        header.add(btnViewResult, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        String[] cols = {"Attempt #", "Exam Title", "Subject", "Score", "Percentage", "Status", "Evaluated At"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);
        ThemeUtil.styleTable(historyTable);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = ThemeUtil.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ThemeUtil.FONT_SMALL);
        lblTitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        valueLabel.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 24));
        valueLabel.setForeground(accent);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        return card;
    }

    public void refreshAll() {
        User user = SessionManager.getCurrentUser();
        if (user == null) return;

        try {
            publishedExams = examService.getPublishedExams();
            examsModel.setRowCount(0);
            for (Exam ex : publishedExams) {
                int used = examinationService.getCompletedAttemptCount(user.getId(), ex.getId());
                examsModel.addRow(new Object[]{
                        ex.getTitle(),
                        ex.getSubject(),
                        ex.getDurationMinutes() + " min",
                        ex.getQuestionCount(),
                        ex.getTotalMarks(),
                        ex.getPassingMarks(),
                        used + " / " + ex.getMaxAttempts()
                });
            }

            studentHistory = resultService.getStudentHistory(user.getId());
            historyModel.setRowCount(0);
            BigDecimal sumPct = BigDecimal.ZERO;
            int passed = 0;
            for (ExamResult r : studentHistory) {
                sumPct = sumPct.add(r.getPercentage());
                if (r.isPassed()) passed++;
                historyModel.addRow(new Object[]{
                        r.getAttemptId(),
                        r.getExamTitle(),
                        r.getSubject(),
                        r.getScore() + " / " + r.getTotalMarks(),
                        r.getPercentage() + "%",
                        r.isPassed() ? "PASSED" : "FAILED",
                        DateTimeUtil.formatDateTime(r.getEvaluatedAt())
                });
            }

            lblAvailableCount.setText(String.valueOf(publishedExams.size()));
            lblCompletedCount.setText(String.valueOf(studentHistory.size()));
            if (!studentHistory.isEmpty()) {
                BigDecimal avg = sumPct.divide(BigDecimal.valueOf(studentHistory.size()), 1, RoundingMode.HALF_UP);
                lblAvgScore.setText(avg + "%");
                int passPct = (int) Math.round((passed * 100.0) / studentHistory.size());
                lblPassRate.setText(passPct + "%");
            } else {
                lblAvgScore.setText("0%");
                lblPassRate.setText("0%");
            }
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void startSelectedExam() {
        int row = examsTable.getSelectedRow();
        if (row < 0 || row >= publishedExams.size()) {
            ThemeUtil.showError(this, "Please select an examination from the table.");
            return;
        }
        Exam exam = publishedExams.get(row);
        User user = SessionManager.getCurrentUser();
        if (user == null) return;

        try {
            ExamAttempt attempt = examinationService.startOrResumeAttempt(user.getId(), exam.getId());
            new ExaminationFrame(exam, attempt, this::refreshAll).setVisible(true);
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void viewSelectedHistoryResult() {
        int row = historyTable.getSelectedRow();
        if (row < 0 || row >= studentHistory.size()) {
            ThemeUtil.showError(this, "Please select an attempt from the history table.");
            return;
        }
        new ResultFrame(studentHistory.get(row)).setVisible(true);
    }

    private void updateGreeting() {
        User user = SessionManager.getCurrentUser();
        if (user != null) {
            lblGreeting.setText("Welcome, " + user.getFullName());
        }
    }

    private void handleLogout() {
        if (ThemeUtil.showConfirm(this, "Sign Out", "Are you sure you want to sign out?")) {
            authService.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
