package com.exampro.ui;

import com.exampro.model.Exam;
import com.exampro.model.Option;
import com.exampro.model.Question;
import com.exampro.service.ExamService;
import com.exampro.service.ServiceException;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionManagementPanel extends JPanel {

    private final ExamService examService;
    private final Runnable onDataChanged;

    private JComboBox<Exam> cmbExams;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Question> currentQuestions = new ArrayList<>();
    private boolean loadingExams = false;

    public QuestionManagementPanel(Runnable onDataChanged) {
        this.examService = new ExamService();
        this.onDataChanged = onDataChanged;
        initUI();
        refreshExams(null);
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ThemeUtil.BG_MAIN);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Question Bank Management");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Add, edit, and organize MCQ questions and correct options for each exam");
        subtitle.setFont(ThemeUtil.FONT_BODY);
        subtitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        titleBox.add(title);
        titleBox.add(subtitle);
        top.add(titleBox, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        selectorPanel.setOpaque(false);
        JLabel lblSelect = new JLabel("Select Exam:");
        lblSelect.setFont(ThemeUtil.FONT_BODY_BOLD);
        cmbExams = new JComboBox<>();
        cmbExams.setPreferredSize(new Dimension(320, 36));
        cmbExams.setFont(ThemeUtil.FONT_BODY);
        cmbExams.addActionListener(e -> {
            if (!loadingExams) {
                loadQuestionsForSelectedExam();
            }
        });
        selectorPanel.add(lblSelect);
        selectorPanel.add(cmbExams);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton btnAdd = ThemeUtil.createPrimaryButton("+ Add Question");
        btnAdd.addActionListener(e -> openQuestionDialog(null));
        JButton btnEdit = ThemeUtil.createSecondaryButton("Edit");
        btnEdit.addActionListener(e -> {
            Question sel = getSelectedQuestion();
            if (sel != null) openQuestionDialog(sel);
        });
        JButton btnDelete = ThemeUtil.createDangerButton("Delete");
        btnDelete.addActionListener(e -> deleteSelectedQuestion());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);

        toolbar.add(selectorPanel, BorderLayout.WEST);
        toolbar.add(btnPanel, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        String[] cols = {"Order", "Question Text", "Marks", "Correct Answer", "Explanation"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ThemeUtil.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(360);
        table.getColumnModel().getColumn(2).setPreferredWidth(65);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshExams(Long selectExamId) {
        loadingExams = true;
        try {
            List<Exam> exams = examService.getAllExams();
            cmbExams.removeAllItems();
            Exam toSelect = null;
            for (Exam ex : exams) {
                cmbExams.addItem(ex);
                if (selectExamId != null && ex.getId().equals(selectExamId)) {
                    toSelect = ex;
                }
            }
            if (toSelect != null) {
                cmbExams.setSelectedItem(toSelect);
            } else if (cmbExams.getItemCount() > 0) {
                cmbExams.setSelectedIndex(0);
            }
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        } finally {
            loadingExams = false;
        }
        loadQuestionsForSelectedExam();
    }

    private void loadQuestionsForSelectedExam() {
        Exam selected = (Exam) cmbExams.getSelectedItem();
        tableModel.setRowCount(0);
        currentQuestions = new ArrayList<>();
        if (selected == null) {
            return;
        }
        try {
            currentQuestions = examService.getQuestionsForExam(selected.getId());
            for (Question q : currentQuestions) {
                String correctText = q.getOptions().stream()
                        .filter(Option::isCorrect)
                        .findFirst()
                        .map(o -> o.getOptionLabel() + ". " + o.getOptionText())
                        .orElse("-");
                tableModel.addRow(new Object[]{
                        q.getOrderIndex(),
                        q.getQuestionText(),
                        q.getMarks(),
                        correctText,
                        q.getExplanation() != null ? q.getExplanation() : "-"
                });
            }
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private Question getSelectedQuestion() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentQuestions.size()) {
            ThemeUtil.showError(this, "Please select a question from the table.");
            return null;
        }
        return currentQuestions.get(row);
    }

    private void deleteSelectedQuestion() {
        Exam exam = (Exam) cmbExams.getSelectedItem();
        Question sel = getSelectedQuestion();
        if (exam == null || sel == null) return;

        if (!ThemeUtil.showConfirm(this, "Delete Question", "Are you sure you want to delete this question?")) {
            return;
        }
        try {
            examService.deleteQuestion(sel.getId(), exam.getId());
            loadQuestionsForSelectedExam();
            if (onDataChanged != null) onDataChanged.run();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void openQuestionDialog(Question existing) {
        Exam exam = (Exam) cmbExams.getSelectedItem();
        if (exam == null) {
            ThemeUtil.showError(this, "Please create and select an exam first.");
            return;
        }

        Window parent = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parent,
                existing == null ? "Add MCQ Question" : "Edit MCQ Question",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(620, 640);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextArea txtQ = new JTextArea(3, 20);
        txtQ.setLineWrap(true);
        txtQ.setWrapStyleWord(true);
        ThemeUtil.styleInput(txtQ);

        JSpinner spMarks = new JSpinner(new SpinnerNumberModel(2, 1, 100, 1));
        JSpinner spOrder = new JSpinner(new SpinnerNumberModel(currentQuestions.size() + 1, 1, 1000, 1));

        JTextField[] optFields = new JTextField[4];
        JRadioButton[] correctRadios = new JRadioButton[4];
        ButtonGroup correctGroup = new ButtonGroup();
        String[] labels = {"A", "B", "C", "D"};

        JPanel optsGrid = new JPanel(new GridLayout(4, 1, 0, 8));
        optsGrid.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            correctRadios[i] = new JRadioButton("Option " + labels[i] + " (Correct)");
            correctRadios[i].setFont(ThemeUtil.FONT_SMALL);
            correctRadios[i].setOpaque(false);
            correctGroup.add(correctRadios[i]);

            optFields[i] = ThemeUtil.createTextField();
            row.add(correctRadios[i], BorderLayout.WEST);
            row.add(optFields[i], BorderLayout.CENTER);
            optsGrid.add(row);
        }
        correctRadios[0].setSelected(true);

        JTextArea txtExplanation = new JTextArea(2, 20);
        txtExplanation.setLineWrap(true);
        txtExplanation.setWrapStyleWord(true);
        ThemeUtil.styleInput(txtExplanation);

        if (existing != null) {
            txtQ.setText(existing.getQuestionText());
            spMarks.setValue(existing.getMarks());
            spOrder.setValue(existing.getOrderIndex());
            txtExplanation.setText(existing.getExplanation() != null ? existing.getExplanation() : "");
            List<Option> opts = existing.getOptions();
            for (int i = 0; i < Math.min(4, opts.size()); i++) {
                optFields[i].setText(opts.get(i).getOptionText());
                if (opts.get(i).isCorrect()) {
                    correctRadios[i].setSelected(true);
                }
            }
        }

        int r = 0;
        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lQ = new JLabel("Question Text *");
        lQ.setFont(ThemeUtil.FONT_BODY_BOLD);
        panel.add(lQ, gbc);

        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(new JScrollPane(txtQ), gbc);

        JPanel metaRow = new JPanel(new GridLayout(1, 2, 12, 0));
        metaRow.setOpaque(false);
        JPanel pMarks = new JPanel(new BorderLayout(0, 4));
        pMarks.setOpaque(false);
        pMarks.add(new JLabel("Marks *"), BorderLayout.NORTH);
        pMarks.add(spMarks, BorderLayout.CENTER);

        JPanel pOrder = new JPanel(new BorderLayout(0, 4));
        pOrder.setOpaque(false);
        pOrder.add(new JLabel("Order #"), BorderLayout.NORTH);
        pOrder.add(spOrder, BorderLayout.CENTER);

        metaRow.add(pMarks);
        metaRow.add(pOrder);
        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(metaRow, gbc);

        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lOpts = new JLabel("Options (Select the single correct answer) *");
        lOpts.setFont(ThemeUtil.FONT_BODY_BOLD);
        panel.add(lOpts, gbc);

        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(optsGrid, gbc);

        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel lExp = new JLabel("Answer Explanation (Optional)");
        lExp.setFont(ThemeUtil.FONT_BODY_BOLD);
        panel.add(lExp, gbc);

        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(new JScrollPane(txtExplanation), gbc);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnBar.setOpaque(false);
        JButton btnCancel = ThemeUtil.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());

        JButton btnSave = ThemeUtil.createPrimaryButton("Save Question");
        btnSave.addActionListener(e -> {
            try {
                Question q = existing != null ? existing : new Question();
                q.setExamId(exam.getId());
                q.setQuestionText(txtQ.getText());
                q.setMarks((Integer) spMarks.getValue());
                q.setOrderIndex((Integer) spOrder.getValue());
                q.setExplanation(txtExplanation.getText());

                List<Option> opts = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    opts.add(new Option(labels[i], optFields[i].getText(), correctRadios[i].isSelected()));
                }
                q.setOptions(opts);

                examService.saveQuestion(q);
                dialog.dispose();
                loadQuestionsForSelectedExam();
                if (onDataChanged != null) onDataChanged.run();
            } catch (ServiceException ex) {
                ThemeUtil.showError(dialog, ex.getMessage());
            }
        });

        btnBar.add(btnCancel);
        btnBar.add(btnSave);
        gbc.gridy = r;
        panel.add(btnBar, gbc);

        dialog.setContentPane(new JScrollPane(panel));
        dialog.setVisible(true);
    }
}
