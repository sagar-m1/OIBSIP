package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.Exam;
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
import java.util.ArrayList;
import java.util.List;

public class AdminDashboard extends JFrame {

    private final AuthenticationService authService;
    private final UserService userService;
    private final ExamService examService;
    private final ResultService resultService;

    private CardLayout cardLayout;
    private JPanel contentArea;
    private JLabel lblGreeting;

    private JLabel lblTotalStudents;
    private JLabel lblTotalExams;
    private JLabel lblPublishedExams;
    private JLabel lblTotalSubmissions;

    private JTable overviewResultsTable;
    private DefaultTableModel overviewResultsModel;

    private JTable allResultsTable;
    private DefaultTableModel allResultsModel;
    private JComboBox<String> cmbExamFilter;
    private List<ExamResult> allResults = new ArrayList<>();
    private List<ExamResult> filteredResults = new ArrayList<>();

    private ExamManagementPanel examPanel;
    private QuestionManagementPanel questionPanel;
    private StudentManagementPanel studentPanel;

    public AdminDashboard() {
        this.authService = new AuthenticationService();
        this.userService = new UserService();
        this.examService = new ExamService();
        this.resultService = new ResultService();
        initUI();
        refreshAll();
    }

    private void initUI() {
        User admin = SessionManager.getCurrentUser();
        setTitle(AppConfig.APP_NAME + " - Admin Console");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(ThemeUtil.BG_MAIN);
        main.add(createTopBar(admin), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(ThemeUtil.BG_MAIN);

        examPanel = new ExamManagementPanel(
                exam -> {
                    questionPanel.refreshExams(exam.getId());
                    cardLayout.show(contentArea, "QUESTIONS");
                },
                this::refreshOverviewAndResults
        );
        questionPanel = new QuestionManagementPanel(this::refreshOverviewAndResults);
        studentPanel = new StudentManagementPanel(this::refreshOverviewAndResults);

        contentArea.add(createOverviewPanel(), "OVERVIEW");
        contentArea.add(examPanel, "EXAMS");
        contentArea.add(questionPanel, "QUESTIONS");
        contentArea.add(studentPanel, "STUDENTS");
        contentArea.add(createAllResultsPanel(), "RESULTS");

        main.add(contentArea, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(ThemeUtil.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel appTitle = new JLabel(AppConfig.APP_NAME);
        appTitle.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 24));
        appTitle.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("ADMINISTRATION");
        roleLbl.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 11));
        roleLbl.setForeground(new Color(96, 165, 250));
        brand.add(appTitle);
        brand.add(Box.createVerticalStrut(4));
        brand.add(roleLbl);
        brand.add(Box.createVerticalStrut(28));

        JPanel nav = new JPanel(new GridLayout(7, 1, 0, 8));
        nav.setOpaque(false);

        JButton btnOverview = createNavButton("Dashboard Overview");
        btnOverview.addActionListener(e -> {
            refreshOverviewAndResults();
            cardLayout.show(contentArea, "OVERVIEW");
        });

        JButton btnExams = createNavButton("Manage Exams");
        btnExams.addActionListener(e -> {
            examPanel.refreshData();
            cardLayout.show(contentArea, "EXAMS");
        });

        JButton btnQuestions = createNavButton("Question Bank");
        btnQuestions.addActionListener(e -> {
            questionPanel.refreshExams(null);
            cardLayout.show(contentArea, "QUESTIONS");
        });

        JButton btnStudents = createNavButton("Manage Students");
        btnStudents.addActionListener(e -> {
            studentPanel.refreshData();
            cardLayout.show(contentArea, "STUDENTS");
        });

        JButton btnResults = createNavButton("Exam Results");
        btnResults.addActionListener(e -> {
            refreshOverviewAndResults();
            cardLayout.show(contentArea, "RESULTS");
        });

        JButton btnProfile = createNavButton("My Profile");
        btnProfile.addActionListener(e -> new ProfileFrame(this::updateGreeting).setVisible(true));

        JButton btnLogout = createNavButton("Sign Out");
        btnLogout.setForeground(new Color(252, 165, 165));
        btnLogout.addActionListener(e -> handleLogout());

        nav.add(btnOverview);
        nav.add(btnExams);
        nav.add(btnQuestions);
        nav.add(btnStudents);
        nav.add(btnResults);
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

    private JPanel createTopBar(User admin) {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeUtil.BORDER_COLOR),
                new EmptyBorder(14, 24, 14, 24)
        ));

        lblGreeting = new JLabel("Admin Console — " + (admin != null ? admin.getFullName() : "Administrator"));
        lblGreeting.setFont(ThemeUtil.FONT_HEADING);
        lblGreeting.setForeground(ThemeUtil.TEXT_PRIMARY);

        JButton btnRefresh = ThemeUtil.createSecondaryButton("Refresh All");
        btnRefresh.addActionListener(e -> refreshAll());

        top.add(lblGreeting, BorderLayout.WEST);
        top.add(btnRefresh, BorderLayout.EAST);
        return top;
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(ThemeUtil.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        lblTotalStudents = new JLabel("0");
        lblTotalExams = new JLabel("0");
        lblPublishedExams = new JLabel("0");
        lblTotalSubmissions = new JLabel("0");

        kpiRow.add(createKpiCard("Registered Students", lblTotalStudents, ThemeUtil.PRIMARY));
        kpiRow.add(createKpiCard("Total Exams", lblTotalExams, ThemeUtil.TEXT_PRIMARY));
        kpiRow.add(createKpiCard("Published Exams", lblPublishedExams, ThemeUtil.SUCCESS));
        kpiRow.add(createKpiCard("Total Submissions", lblTotalSubmissions, ThemeUtil.WARNING));
        panel.add(kpiRow, BorderLayout.NORTH);

        JPanel recentCard = ThemeUtil.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 12));
        JLabel title = new JLabel("Recent Examination Submissions");
        title.setFont(ThemeUtil.FONT_HEADING);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        recentCard.add(title, BorderLayout.NORTH);

        String[] cols = {"Attempt #", "Student", "Exam", "Score", "Percentage", "Status", "Evaluated At"};
        overviewResultsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        overviewResultsTable = new JTable(overviewResultsModel);
        ThemeUtil.styleTable(overviewResultsTable);
        JScrollPane scroll = new JScrollPane(overviewResultsTable);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        recentCard.add(scroll, BorderLayout.CENTER);

        panel.add(recentCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAllResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(ThemeUtil.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);
        JLabel title = new JLabel("All Examination Results");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);
        cmbExamFilter = new JComboBox<>();
        cmbExamFilter.setPreferredSize(new Dimension(240, 36));
        cmbExamFilter.addActionListener(e -> applyResultFilter());

        JButton btnViewDetail = ThemeUtil.createPrimaryButton("View Detailed Result");
        btnViewDetail.addActionListener(e -> {
            int row = allResultsTable.getSelectedRow();
            if (row < 0 || row >= filteredResults.size()) {
                ThemeUtil.showError(this, "Please select a result row.");
                return;
            }
            new ResultFrame(filteredResults.get(row)).setVisible(true);
        });

        controls.add(new JLabel("Filter by Exam:"));
        controls.add(cmbExamFilter);
        controls.add(btnViewDetail);

        top.add(title, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Attempt #", "Student", "Username", "Exam", "Subject", "Score", "Percentage", "Status", "Evaluated At"};
        allResultsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        allResultsTable = new JTable(allResultsModel);
        ThemeUtil.styleTable(allResultsTable);
        allResultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(allResultsTable);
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
        valueLabel.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 26));
        valueLabel.setForeground(accent);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        return card;
    }

    public void refreshAll() {
        refreshOverviewAndResults();
        examPanel.refreshData();
        questionPanel.refreshExams(null);
        studentPanel.refreshData();
    }

    private void refreshOverviewAndResults() {
        try {
            int students = userService.countStudents();
            List<Exam> exams = examService.getAllExams();
            long publishedCount = exams.stream().filter(e -> e.getStatus() == Exam.Status.PUBLISHED).count();
            allResults = resultService.getAllResults();

            lblTotalStudents.setText(String.valueOf(students));
            lblTotalExams.setText(String.valueOf(exams.size()));
            lblPublishedExams.setText(String.valueOf(publishedCount));
            lblTotalSubmissions.setText(String.valueOf(allResults.size()));

            overviewResultsModel.setRowCount(0);
            int limit = Math.min(15, allResults.size());
            for (int i = 0; i < limit; i++) {
                ExamResult r = allResults.get(i);
                overviewResultsModel.addRow(new Object[]{
                        r.getAttemptId(),
                        r.getStudentName(),
                        r.getExamTitle(),
                        r.getScore() + " / " + r.getTotalMarks(),
                        r.getPercentage() + "%",
                        r.isPassed() ? "PASSED" : "FAILED",
                        DateTimeUtil.formatDateTime(r.getEvaluatedAt())
                });
            }

            // Populate exam filter dropdown
            Object prevSelection = cmbExamFilter.getSelectedItem();
            cmbExamFilter.removeAllItems();
            cmbExamFilter.addItem("All Exams");
            for (Exam ex : exams) {
                cmbExamFilter.addItem(ex.getTitle());
            }
            if (prevSelection != null) {
                cmbExamFilter.setSelectedItem(prevSelection);
            }
            applyResultFilter();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void applyResultFilter() {
        if (allResultsModel == null) return;
        String selectedExam = (String) cmbExamFilter.getSelectedItem();
        filteredResults = new ArrayList<>();
        allResultsModel.setRowCount(0);
        for (ExamResult r : allResults) {
            if (selectedExam == null || "All Exams".equals(selectedExam)
                    || selectedExam.equals(r.getExamTitle())) {
                filteredResults.add(r);
                allResultsModel.addRow(new Object[]{
                        r.getAttemptId(),
                        r.getStudentName(),
                        r.getStudentUsername(),
                        r.getExamTitle(),
                        r.getSubject(),
                        r.getScore() + " / " + r.getTotalMarks(),
                        r.getPercentage() + "%",
                        r.isPassed() ? "PASSED" : "FAILED",
                        DateTimeUtil.formatDateTime(r.getEvaluatedAt())
                });
            }
        }
    }

    private void updateGreeting() {
        User admin = SessionManager.getCurrentUser();
        if (admin != null) {
            lblGreeting.setText("Admin Console — " + admin.getFullName());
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
