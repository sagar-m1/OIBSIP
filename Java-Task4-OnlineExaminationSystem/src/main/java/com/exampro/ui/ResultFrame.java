package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.*;
import com.exampro.service.ExamService;
import com.exampro.service.ExaminationService;
import com.exampro.util.DateTimeUtil;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ResultFrame extends JFrame {

    private final ExamResult result;
    private final ExamService examService;
    private final ExaminationService examinationService;

    public ResultFrame(ExamResult result) {
        this.result = result;
        this.examService = new ExamService();
        this.examinationService = new ExaminationService();
        initUI();
    }

    private void initUI() {
        setTitle(AppConfig.APP_NAME + " - Examination Result");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(840, 580));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(ThemeUtil.BG_MAIN);
        root.setBorder(new EmptyBorder(22, 26, 22, 26));

        // Top Header Card
        JPanel headerCard = ThemeUtil.createCardPanel();
        headerCard.setLayout(new BorderLayout(16, 8));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblExam = new JLabel(result.getExamTitle() != null ? result.getExamTitle() : "Examination Result");
        lblExam.setFont(ThemeUtil.FONT_TITLE);
        lblExam.setForeground(ThemeUtil.TEXT_PRIMARY);

        JLabel lblMeta = new JLabel("Subject: " + safe(result.getSubject())
                + "  •  Student: " + safe(result.getStudentName())
                + "  •  Evaluated: " + DateTimeUtil.formatDateTime(result.getEvaluatedAt()));
        lblMeta.setFont(ThemeUtil.FONT_BODY);
        lblMeta.setForeground(ThemeUtil.TEXT_SECONDARY);

        titleBox.add(lblExam);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblMeta);

        JLabel statusBadge = new JLabel(result.isPassed() ? "  PASSED  " : "  FAILED  ", SwingConstants.CENTER);
        statusBadge.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 16));
        statusBadge.setOpaque(true);
        statusBadge.setForeground(result.isPassed() ? ThemeUtil.SUCCESS : ThemeUtil.DANGER);
        statusBadge.setBackground(result.isPassed() ? ThemeUtil.SUCCESS_BG : ThemeUtil.DANGER_BG);
        statusBadge.setBorder(new EmptyBorder(10, 18, 10, 18));

        headerCard.add(titleBox, BorderLayout.CENTER);
        headerCard.add(statusBadge, BorderLayout.EAST);

        // KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(createKpiCard("Score", result.getScore() + " / " + result.getTotalMarks(), ThemeUtil.PRIMARY));
        kpiRow.add(createKpiCard("Percentage", result.getPercentage() + "%",
                result.isPassed() ? ThemeUtil.SUCCESS : ThemeUtil.DANGER));
        kpiRow.add(createKpiCard("Correct / Wrong",
                result.getCorrectAnswers() + " / " + result.getWrongAnswers(), ThemeUtil.TEXT_PRIMARY));
        kpiRow.add(createKpiCard("Attempted",
                result.getAttemptedQuestions() + " / " + result.getTotalQuestions(), ThemeUtil.WARNING));

        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setOpaque(false);
        topStack.add(headerCard, BorderLayout.NORTH);
        topStack.add(kpiRow, BorderLayout.CENTER);
        root.add(topStack, BorderLayout.NORTH);

        // Question-by-Question Review Table
        JPanel reviewCard = ThemeUtil.createCardPanel();
        reviewCard.setLayout(new BorderLayout(0, 10));
        JLabel reviewTitle = new JLabel("Question-by-Question Answer Review");
        reviewTitle.setFont(ThemeUtil.FONT_HEADING);
        reviewTitle.setForeground(ThemeUtil.TEXT_PRIMARY);
        reviewCard.add(reviewTitle, BorderLayout.NORTH);

        String[] cols = {"#", "Question", "Your Answer", "Correct Answer", "Status", "Marks", "Explanation"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        ThemeUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(75);
        table.getColumnModel().getColumn(5).setPreferredWidth(55);
        table.getColumnModel().getColumn(6).setPreferredWidth(210);

        populateReviewTable(model);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        reviewCard.add(scroll, BorderLayout.CENTER);
        root.add(reviewCard, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        JButton btnClose = ThemeUtil.createPrimaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void populateReviewTable(DefaultTableModel model) {
        try {
            List<Question> questions = examService.getQuestionsForExam(result.getExamId());
            Map<Long, StudentAnswer> answers = examinationService.getAttemptAnswers(result.getAttemptId());
            int idx = 1;
            for (Question q : questions) {
                StudentAnswer ans = answers.get(q.getId());
                Long selectedId = ans != null ? ans.getSelectedOptionId() : null;

                String yourAnswer = "Not Attempted";
                String correctAnswer = "";
                boolean isCorrect = false;

                for (Option opt : q.getOptions()) {
                    if (opt.isCorrect()) {
                        correctAnswer = opt.getOptionLabel() + ". " + opt.getOptionText();
                    }
                    if (selectedId != null && selectedId.equals(opt.getId())) {
                        yourAnswer = opt.getOptionLabel() + ". " + opt.getOptionText();
                        if (opt.isCorrect()) {
                            isCorrect = true;
                        }
                    }
                }

                String status = selectedId == null ? "Skipped" : (isCorrect ? "Correct" : "Wrong");
                String marks = (isCorrect ? q.getMarks() : 0) + " / " + q.getMarks();
                String explanation = q.getExplanation() != null ? q.getExplanation() : "-";

                model.addRow(new Object[]{
                        idx++, q.getQuestionText(), yourAnswer, correctAnswer, status, marks, explanation
                });
            }
        } catch (Exception ignored) {
            // Keep UI resilient
        }
    }

    private JPanel createKpiCard(String label, String value, Color accent) {
        JPanel card = ThemeUtil.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeUtil.FONT_SMALL);
        lbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        JLabel val = new JLabel(value);
        val.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 22));
        val.setForeground(accent);
        card.add(lbl);
        card.add(Box.createVerticalStrut(6));
        card.add(val);
        return card;
    }

    private String safe(String val) {
        return val != null ? val : "-";
    }
}
