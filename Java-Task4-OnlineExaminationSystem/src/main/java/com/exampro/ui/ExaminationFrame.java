package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.*;
import com.exampro.service.ExamService;
import com.exampro.service.ExaminationService;
import com.exampro.service.ServiceException;
import com.exampro.util.DateTimeUtil;
import com.exampro.util.SessionManager;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

public class ExaminationFrame extends JFrame {

    private final Exam exam;
    private final ExamAttempt attempt;
    private final List<Question> questions;
    private final Map<Long, StudentAnswer> answerMap;
    private final ExaminationService examinationService;
    private final Runnable onExamCompleted;

    private int currentIndex = 0;
    private int secondsRemaining;
    private int tickCounter = 0;
    private boolean submitted = false;

    private Timer countdownTimer;
    private JLabel lblTimer;
    private JLabel lblQuestionCounter;
    private JLabel lblQuestionMarks;
    private JTextArea txtQuestion;
    private ButtonGroup optionGroup;
    private JRadioButton[] optionRadios;
    private JCheckBox chkMarkReview;
    private JButton btnPrevious;
    private JButton btnNext;
    private JButton[] paletteButtons;

    public ExaminationFrame(Exam exam, ExamAttempt attempt, Runnable onExamCompleted) {
        this.exam = exam;
        this.attempt = attempt;
        this.onExamCompleted = onExamCompleted;
        this.examinationService = new ExaminationService();
        ExamService examService = new ExamService();
        this.questions = examService.getQuestionsForExam(exam.getId());
        this.answerMap = examinationService.getAttemptAnswers(attempt.getId());
        this.secondsRemaining = Math.max(1, attempt.getTimeRemainingSeconds());

        initUI();
        renderQuestion(0);
        startTimer();
    }

    private void initUI() {
        User student = SessionManager.getCurrentUser();
        setTitle(AppConfig.APP_NAME + " - " + exam.getTitle());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1080, 700);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(ThemeUtil.BG_MAIN);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setBackground(ThemeUtil.SIDEBAR_BG);
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel examInfo = new JPanel();
        examInfo.setOpaque(false);
        examInfo.setLayout(new BoxLayout(examInfo, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel(exam.getTitle());
        lblTitle.setFont(ThemeUtil.FONT_HEADING);
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Subject: " + exam.getSubject()
                + (student != null ? "  |  Candidate: " + student.getFullName() : ""));
        lblSub.setFont(ThemeUtil.FONT_SMALL);
        lblSub.setForeground(new Color(203, 213, 225));
        examInfo.add(lblTitle);
        examInfo.add(Box.createVerticalStrut(2));
        examInfo.add(lblSub);

        JPanel timerBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        timerBox.setOpaque(false);
        JLabel lblTimerPrefix = new JLabel("Time Remaining:");
        lblTimerPrefix.setFont(ThemeUtil.FONT_BODY_BOLD);
        lblTimerPrefix.setForeground(new Color(203, 213, 225));

        lblTimer = new JLabel(DateTimeUtil.formatCountdown(secondsRemaining));
        lblTimer.setFont(ThemeUtil.FONT_MONO_TIMER);
        lblTimer.setOpaque(true);
        lblTimer.setBackground(new Color(30, 41, 59));
        lblTimer.setForeground(new Color(134, 239, 172));
        lblTimer.setBorder(new CompoundBorder(
                new LineBorder(new Color(71, 85, 105), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));

        timerBox.add(lblTimerPrefix);
        timerBox.add(lblTimer);

        topBar.add(examInfo, BorderLayout.CENTER);
        topBar.add(timerBox, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Main Split: Question Area + Palette Sidebar
        JPanel mainArea = new JPanel(new BorderLayout(16, 0));
        mainArea.setOpaque(false);

        mainArea.add(createQuestionCard(), BorderLayout.CENTER);
        mainArea.add(createPaletteSidebar(), BorderLayout.EAST);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createQuestionCard() {
        JPanel card = ThemeUtil.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        // Question header
        JPanel qHeader = new JPanel(new BorderLayout());
        qHeader.setOpaque(false);
        lblQuestionCounter = new JLabel("Question 1 of " + questions.size());
        lblQuestionCounter.setFont(ThemeUtil.FONT_HEADING);
        lblQuestionCounter.setForeground(ThemeUtil.PRIMARY);

        lblQuestionMarks = new JLabel("Marks: 1");
        lblQuestionMarks.setFont(ThemeUtil.FONT_BODY_BOLD);
        lblQuestionMarks.setForeground(ThemeUtil.TEXT_SECONDARY);

        qHeader.add(lblQuestionCounter, BorderLayout.WEST);
        qHeader.add(lblQuestionMarks, BorderLayout.EAST);
        card.add(qHeader, BorderLayout.NORTH);

        // Question body + Options
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        txtQuestion = new JTextArea();
        txtQuestion.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.PLAIN, 16));
        txtQuestion.setForeground(ThemeUtil.TEXT_PRIMARY);
        txtQuestion.setBackground(new Color(248, 250, 252));
        txtQuestion.setEditable(false);
        txtQuestion.setLineWrap(true);
        txtQuestion.setWrapStyleWord(true);
        txtQuestion.setBorder(new EmptyBorder(14, 14, 14, 14));
        JScrollPane qScroll = new JScrollPane(txtQuestion);
        qScroll.setPreferredSize(new Dimension(0, 130));
        qScroll.setBorder(new LineBorder(ThemeUtil.BORDER_COLOR, 1, true));
        body.add(qScroll, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setOpaque(false);
        optionGroup = new ButtonGroup();
        optionRadios = new JRadioButton[4];

        for (int i = 0; i < 4; i++) {
            JRadioButton rb = new JRadioButton();
            rb.setFont(ThemeUtil.FONT_BODY);
            rb.setForeground(ThemeUtil.TEXT_PRIMARY);
            rb.setBackground(Color.WHITE);
            rb.setOpaque(true);
            rb.setFocusPainted(false);
            rb.setBorder(new CompoundBorder(
                    new LineBorder(ThemeUtil.BORDER_COLOR, 1, true),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            rb.setBorderPainted(true);
            rb.addActionListener(e -> saveCurrentSelection());
            optionGroup.add(rb);
            optionRadios[i] = rb;
            optionsPanel.add(rb);
        }
        body.add(optionsPanel, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);

        // Bottom controls
        JPanel controls = new JPanel(new BorderLayout());
        controls.setOpaque(false);
        controls.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);

        JButton btnClear = ThemeUtil.createSecondaryButton("Clear Response");
        btnClear.addActionListener(e -> {
            optionGroup.clearSelection();
            saveCurrentSelection();
        });

        chkMarkReview = new JCheckBox("Mark for Review");
        chkMarkReview.setFont(ThemeUtil.FONT_BODY_BOLD);
        chkMarkReview.setForeground(ThemeUtil.WARNING);
        chkMarkReview.setOpaque(false);
        chkMarkReview.addActionListener(e -> saveCurrentSelection());

        leftControls.add(btnClear);
        leftControls.add(chkMarkReview);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);

        btnPrevious = ThemeUtil.createSecondaryButton("← Previous");
        btnPrevious.addActionListener(e -> navigateTo(currentIndex - 1));

        btnNext = ThemeUtil.createPrimaryButton("Save & Next →");
        btnNext.addActionListener(e -> {
            saveCurrentSelection();
            if (currentIndex < questions.size() - 1) {
                navigateTo(currentIndex + 1);
            }
        });

        rightControls.add(btnPrevious);
        rightControls.add(btnNext);

        controls.add(leftControls, BorderLayout.WEST);
        controls.add(rightControls, BorderLayout.EAST);
        card.add(controls, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createPaletteSidebar() {
        JPanel sidebar = ThemeUtil.createCardPanel();
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Question Palette");
        title.setFont(ThemeUtil.FONT_HEADING);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        sidebar.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 5, 8, 8));
        grid.setOpaque(false);
        paletteButtons = new JButton[questions.size()];
        for (int i = 0; i < questions.size(); i++) {
            final int idx = i;
            JButton btn = new JButton(String.valueOf(i + 1));
            btn.setFont(ThemeUtil.FONT_BODY_BOLD);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setPreferredSize(new Dimension(42, 38));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> navigateTo(idx));
            paletteButtons[i] = btn;
            grid.add(btn);
        }

        JScrollPane gridScroll = new JScrollPane(grid);
        gridScroll.setBorder(null);
        gridScroll.setOpaque(false);
        gridScroll.getViewport().setOpaque(false);
        sidebar.add(gridScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        JPanel legend = new JPanel(new GridLayout(3, 1, 0, 4));
        legend.setOpaque(false);
        legend.add(createLegendItem("Answered", ThemeUtil.SUCCESS_BG, ThemeUtil.SUCCESS));
        legend.add(createLegendItem("Marked for Review", ThemeUtil.WARNING_BG, ThemeUtil.WARNING));
        legend.add(createLegendItem("Not Answered", new Color(241, 245, 249), ThemeUtil.TEXT_SECONDARY));
        bottom.add(legend, BorderLayout.NORTH);

        JButton btnSubmit = ThemeUtil.createSuccessButton("Submit Examination");
        btnSubmit.setPreferredSize(new Dimension(0, 44));
        btnSubmit.addActionListener(e -> confirmAndSubmit());
        bottom.add(btnSubmit, BorderLayout.SOUTH);

        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createLegendItem(String text, Color bg, Color fg) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        item.setOpaque(false);
        JLabel box = new JLabel("  ");
        box.setOpaque(true);
        box.setBackground(bg);
        box.setBorder(new LineBorder(fg, 1));
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeUtil.FONT_SMALL);
        lbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        item.add(box);
        item.add(lbl);
        return item;
    }

    private void navigateTo(int index) {
        if (index >= 0 && index < questions.size()) {
            renderQuestion(index);
        }
    }

    private void renderQuestion(int index) {
        currentIndex = index;
        Question q = questions.get(index);
        lblQuestionCounter.setText("Question " + (index + 1) + " of " + questions.size());
        lblQuestionMarks.setText("Marks: " + q.getMarks());
        txtQuestion.setText(q.getQuestionText());
        txtQuestion.setCaretPosition(0);

        StudentAnswer saved = answerMap.get(q.getId());
        Long selectedOptId = saved != null ? saved.getSelectedOptionId() : null;
        chkMarkReview.setSelected(saved != null && saved.isMarkedForReview());

        optionGroup.clearSelection();
        List<Option> opts = q.getOptions();
        for (int i = 0; i < optionRadios.length; i++) {
            if (i < opts.size()) {
                Option opt = opts.get(i);
                optionRadios[i].setVisible(true);
                optionRadios[i].setText("<html><body style='width: 500px;'><b>"
                        + opt.getOptionLabel() + ".</b> " + escapeHtml(opt.getOptionText()) + "</body></html>");
                optionRadios[i].setActionCommand(String.valueOf(opt.getId()));
                if (selectedOptId != null && selectedOptId.equals(opt.getId())) {
                    optionRadios[i].setSelected(true);
                }
            } else {
                optionRadios[i].setVisible(false);
            }
        }

        btnPrevious.setEnabled(index > 0);
        btnNext.setText(index == questions.size() - 1 ? "Save Answer" : "Save & Next →");

        refreshPalette();
    }

    private void saveCurrentSelection() {
        Question q = questions.get(currentIndex);
        ButtonModel selected = optionGroup.getSelection();
        Long selectedOptId = selected != null ? Long.parseLong(selected.getActionCommand()) : null;
        boolean marked = chkMarkReview.isSelected();

        StudentAnswer ans = answerMap.getOrDefault(q.getId(), new StudentAnswer());
        ans.setAttemptId(attempt.getId());
        ans.setQuestionId(q.getId());
        ans.setSelectedOptionId(selectedOptId);
        ans.setMarkedForReview(marked);
        answerMap.put(q.getId(), ans);

        try {
            examinationService.saveAnswer(attempt.getId(), q.getId(), selectedOptId, marked);
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
        refreshPalette();
    }

    private void refreshPalette() {
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            StudentAnswer ans = answerMap.get(q.getId());
            JButton btn = paletteButtons[i];

            boolean isCurrent = (i == currentIndex);
            boolean isMarked = ans != null && ans.isMarkedForReview();
            boolean isAnswered = ans != null && ans.getSelectedOptionId() != null;

            if (isMarked) {
                btn.setBackground(ThemeUtil.WARNING_BG);
                btn.setForeground(ThemeUtil.WARNING);
            } else if (isAnswered) {
                btn.setBackground(ThemeUtil.SUCCESS_BG);
                btn.setForeground(ThemeUtil.SUCCESS);
            } else {
                btn.setBackground(new Color(241, 245, 249));
                btn.setForeground(ThemeUtil.TEXT_SECONDARY);
            }

            if (isCurrent) {
                btn.setBorder(new LineBorder(ThemeUtil.PRIMARY, 2, true));
            } else {
                btn.setBorder(new LineBorder(ThemeUtil.BORDER_COLOR, 1, true));
            }
        }
    }

    private void startTimer() {
        countdownTimer = new Timer(1000, e -> {
            if (submitted) {
                return;
            }
            secondsRemaining--;
            tickCounter++;
            lblTimer.setText(DateTimeUtil.formatCountdown(secondsRemaining));

            if (secondsRemaining <= 60) {
                lblTimer.setForeground(new Color(252, 165, 165));
            } else if (secondsRemaining <= 300) {
                lblTimer.setForeground(new Color(253, 224, 71));
            }

            if (tickCounter % AppConfig.AUTO_SAVE_INTERVAL_SECONDS == 0) {
                examinationService.updateTimeRemaining(attempt.getId(), secondsRemaining);
            }

            if (secondsRemaining <= 0) {
                countdownTimer.stop();
                ThemeUtil.showInfo(this, "Time is up! Your examination will now be submitted automatically.");
                submitExam(true);
            }
        });
        countdownTimer.start();
    }

    private void confirmAndSubmit() {
        int answered = 0;
        int marked = 0;
        for (Question q : questions) {
            StudentAnswer ans = answerMap.get(q.getId());
            if (ans != null) {
                if (ans.getSelectedOptionId() != null) {
                    answered++;
                }
                if (ans.isMarkedForReview()) {
                    marked++;
                }
            }
        }
        int unanswered = questions.size() - answered;
        String msg = String.format(
                "Are you sure you want to submit your examination?\n\n" +
                        "Total Questions: %d\nAnswered: %d\nUnanswered: %d\nMarked for Review: %d",
                questions.size(), answered, unanswered, marked);

        if (ThemeUtil.showConfirm(this, "Confirm Submission", msg)) {
            submitExam(false);
        }
    }

    private void submitExam(boolean timedOut) {
        if (submitted) {
            return;
        }
        submitted = true;
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        try {
            ExamResult result = examinationService.submitAttempt(attempt.getId(), timedOut, secondsRemaining);
            dispose();
            if (onExamCompleted != null) {
                onExamCompleted.run();
            }
            new ResultFrame(result).setVisible(true);
        } catch (ServiceException ex) {
            submitted = false;
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void handleWindowClose() {
        if (submitted) {
            dispose();
            return;
        }
        int choice = JOptionPane.showOptionDialog(
                this,
                "Your exam is currently in progress. What would you like to do?",
                "Exit Examination",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                new String[]{"Submit & Exit", "Save Progress & Pause", "Continue Exam"},
                "Continue Exam"
        );
        if (choice == 0) {
            submitExam(false);
        } else if (choice == 1) {
            if (countdownTimer != null) {
                countdownTimer.stop();
            }
            examinationService.updateTimeRemaining(attempt.getId(), secondsRemaining);
            dispose();
        }
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
