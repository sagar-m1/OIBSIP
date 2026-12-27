package com.exampro.ui;

import com.exampro.model.Exam;
import com.exampro.model.User;
import com.exampro.service.ExamService;
import com.exampro.service.ServiceException;
import com.exampro.util.SessionManager;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ExamManagementPanel extends JPanel {

    private final ExamService examService;
    private final Consumer<Exam> onManageQuestions;
    private final Runnable onDataChanged;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private List<Exam> allExams = new ArrayList<>();
    private List<Exam> filteredExams = new ArrayList<>();

    public ExamManagementPanel(Consumer<Exam> onManageQuestions, Runnable onDataChanged) {
        this.examService = new ExamService();
        this.onManageQuestions = onManageQuestions;
        this.onDataChanged = onDataChanged;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeUtil.BG_MAIN);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Header + Actions
        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Examination Management");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Create, edit, publish, archive, and organize examinations");
        subtitle.setFont(ThemeUtil.FONT_BODY);
        subtitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        titleBox.add(title);
        titleBox.add(subtitle);
        top.add(titleBox, BorderLayout.WEST);

        JButton btnCreate = ThemeUtil.createPrimaryButton("+ Create New Exam");
        btnCreate.addActionListener(e -> openExamDialog(null));
        top.add(btnCreate, BorderLayout.EAST);

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        txtSearch = ThemeUtil.createTextField();
        txtSearch.setPreferredSize(new Dimension(260, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by title or subject...");
        JButton btnSearch = ThemeUtil.createSecondaryButton("Search");
        btnSearch.addActionListener(e -> applyFilter());
        txtSearch.addActionListener(e -> applyFilter());
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton btnEdit = ThemeUtil.createSecondaryButton("Edit");
        btnEdit.addActionListener(e -> {
            Exam sel = getSelectedExam();
            if (sel != null) openExamDialog(sel);
        });

        JButton btnQuestions = ThemeUtil.createPrimaryButton("Manage Questions");
        btnQuestions.addActionListener(e -> {
            Exam sel = getSelectedExam();
            if (sel != null && onManageQuestions != null) {
                onManageQuestions.accept(sel);
            }
        });

        JButton btnPublish = ThemeUtil.createSuccessButton("Publish");
        btnPublish.addActionListener(e -> publishSelected());

        JButton btnArchive = ThemeUtil.createWarningButton("Archive");
        btnArchive.addActionListener(e -> archiveSelected());

        JButton btnDelete = ThemeUtil.createDangerButton("Delete");
        btnDelete.addActionListener(e -> deleteSelected());

        actionPanel.add(btnEdit);
        actionPanel.add(btnQuestions);
        actionPanel.add(btnPublish);
        actionPanel.add(btnArchive);
        actionPanel.add(btnDelete);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        JPanel northContainer = new JPanel(new BorderLayout(0, 14));
        northContainer.setOpaque(false);
        northContainer.add(top, BorderLayout.NORTH);
        northContainer.add(toolbar, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Title", "Subject", "Duration", "Questions", "Total Marks", "Pass Marks", "Max Attempts", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ThemeUtil.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            allExams = examService.getAllExams();
            applyFilter();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void applyFilter() {
        String q = txtSearch.getText().trim().toLowerCase();
        filteredExams = new ArrayList<>();
        tableModel.setRowCount(0);
        for (Exam exam : allExams) {
            if (q.isEmpty()
                    || exam.getTitle().toLowerCase().contains(q)
                    || exam.getSubject().toLowerCase().contains(q)) {
                filteredExams.add(exam);
                tableModel.addRow(new Object[]{
                        exam.getId(),
                        exam.getTitle(),
                        exam.getSubject(),
                        exam.getDurationMinutes() + " min",
                        exam.getQuestionCount(),
                        exam.getTotalMarks(),
                        exam.getPassingMarks(),
                        exam.getMaxAttempts(),
                        exam.getStatus().name()
                });
            }
        }
    }

    private Exam getSelectedExam() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= filteredExams.size()) {
            ThemeUtil.showError(this, "Please select an exam from the table first.");
            return null;
        }
        return filteredExams.get(row);
    }

    private void publishSelected() {
        Exam sel = getSelectedExam();
        if (sel == null) return;
        try {
            examService.publishExam(sel.getId());
            ThemeUtil.showInfo(this, "Exam '" + sel.getTitle() + "' is now PUBLISHED.");
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void archiveSelected() {
        Exam sel = getSelectedExam();
        if (sel == null) return;
        try {
            examService.archiveExam(sel.getId());
            ThemeUtil.showInfo(this, "Exam '" + sel.getTitle() + "' has been ARCHIVED.");
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        Exam sel = getSelectedExam();
        if (sel == null) return;
        if (!ThemeUtil.showConfirm(this, "Delete Exam",
                "Delete '" + sel.getTitle() + "'? This will also delete all its questions and attempts.")) {
            return;
        }
        try {
            examService.deleteExam(sel.getId());
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void openExamDialog(Exam existing) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parentWindow,
                existing == null ? "Create New Exam" : "Edit Exam",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(520, 540);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txtTitle = ThemeUtil.createTextField();
        JTextField txtSubject = ThemeUtil.createTextField();
        JTextArea txtDesc = new JTextArea(3, 20);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        ThemeUtil.styleInput(txtDesc);

        JSpinner spDuration = new JSpinner(new SpinnerNumberModel(30, 1, 600, 5));
        JSpinner spPassing = new JSpinner(new SpinnerNumberModel(10, 0, 1000, 1));
        JSpinner spMaxAttempts = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

        if (existing != null) {
            txtTitle.setText(existing.getTitle());
            txtSubject.setText(existing.getSubject());
            txtDesc.setText(existing.getDescription() != null ? existing.getDescription() : "");
            spDuration.setValue(existing.getDurationMinutes());
            spPassing.setValue(existing.getPassingMarks());
            spMaxAttempts.setValue(existing.getMaxAttempts());
        }

        int r = 0;
        r = addDialogRow(panel, gbc, r, "Exam Title *", txtTitle);
        r = addDialogRow(panel, gbc, r, "Subject *", txtSubject);
        r = addDialogRow(panel, gbc, r, "Description", new JScrollPane(txtDesc));

        JPanel numRow = new JPanel(new GridLayout(1, 3, 10, 0));
        numRow.setOpaque(false);
        numRow.add(wrapSpinner("Duration (mins) *", spDuration));
        numRow.add(wrapSpinner("Passing Marks *", spPassing));
        numRow.add(wrapSpinner("Max Attempts *", spMaxAttempts));

        gbc.gridy = r++;
        gbc.insets = new Insets(6, 0, 14, 0);
        panel.add(numRow, gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnBar.setOpaque(false);
        JButton btnCancel = ThemeUtil.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());

        JButton btnSave = ThemeUtil.createPrimaryButton(existing == null ? "Create Exam" : "Save Changes");
        btnSave.addActionListener(e -> {
            try {
                Exam exam = existing != null ? existing : new Exam();
                exam.setTitle(txtTitle.getText());
                exam.setSubject(txtSubject.getText());
                exam.setDescription(txtDesc.getText());
                exam.setDurationMinutes((Integer) spDuration.getValue());
                exam.setPassingMarks((Integer) spPassing.getValue());
                exam.setMaxAttempts((Integer) spMaxAttempts.getValue());

                if (existing == null) {
                    User current = SessionManager.getCurrentUser();
                    if (current != null) exam.setCreatedBy(current.getId());
                    exam.setStatus(Exam.Status.DRAFT);
                    examService.createExam(exam);
                } else {
                    examService.updateExam(exam);
                }
                dialog.dispose();
                refreshData();
                if (onDataChanged != null) onDataChanged.run();
            } catch (ServiceException ex) {
                ThemeUtil.showError(dialog, ex.getMessage());
            }
        });

        btnBar.add(btnCancel);
        btnBar.add(btnSave);
        gbc.gridy = r;
        gbc.insets = new Insets(8, 0, 0, 0);
        panel.add(btnBar, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private int addDialogRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeUtil.FONT_BODY_BOLD);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(lbl, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(comp, gbc);
        return row;
    }

    private JPanel wrapSpinner(String label, JSpinner spinner) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeUtil.FONT_SMALL);
        lbl.setForeground(ThemeUtil.TEXT_SECONDARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(spinner, BorderLayout.CENTER);
        return p;
    }
}
