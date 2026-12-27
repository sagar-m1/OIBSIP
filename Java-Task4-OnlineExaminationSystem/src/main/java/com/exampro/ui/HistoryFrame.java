package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.ExamResult;
import com.exampro.model.User;
import com.exampro.service.ResultService;
import com.exampro.service.ServiceException;
import com.exampro.util.DateTimeUtil;
import com.exampro.util.SessionManager;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistoryFrame extends JFrame {

    private final ResultService resultService;
    private final Long studentId;
    private final String studentName;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<ExamResult> results;

    public HistoryFrame() {
        User current = SessionManager.getCurrentUser();
        this.studentId = current != null ? current.getId() : null;
        this.studentName = current != null ? current.getFullName() : "Student";
        this.resultService = new ResultService();
        initUI();
        loadHistory();
    }

    public HistoryFrame(Long studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.resultService = new ResultService();
        initUI();
        loadHistory();
    }

    private void initUI() {
        setTitle(AppConfig.APP_NAME + " - Examination History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 560);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(ThemeUtil.BG_MAIN);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Examination History — " + studentName);
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Review all previous examination attempts and detailed scorecards");
        subtitle.setFont(ThemeUtil.FONT_BODY);
        subtitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JButton btnViewDetail = ThemeUtil.createPrimaryButton("View Detailed Result");
        btnViewDetail.addActionListener(e -> openSelectedResult());
        header.add(btnViewDetail, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        String[] cols = {"Attempt #", "Exam Title", "Subject", "Score", "Percentage", "Status", "Submitted At"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ThemeUtil.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        root.add(scrollPane, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void loadHistory() {
        if (studentId == null) {
            return;
        }
        try {
            results = resultService.getStudentHistory(studentId);
            tableModel.setRowCount(0);
            for (ExamResult r : results) {
                tableModel.addRow(new Object[]{
                        r.getAttemptId(),
                        r.getExamTitle(),
                        r.getSubject(),
                        r.getScore() + " / " + r.getTotalMarks(),
                        r.getPercentage() + "%",
                        r.isPassed() ? "PASSED" : "FAILED",
                        DateTimeUtil.formatDateTime(r.getEvaluatedAt())
                });
            }
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void openSelectedResult() {
        int row = table.getSelectedRow();
        if (row < 0 || results == null || row >= results.size()) {
            ThemeUtil.showError(this, "Please select an examination attempt from the table.");
            return;
        }
        ExamResult selected = results.get(row);
        new ResultFrame(selected).setVisible(true);
    }
}
