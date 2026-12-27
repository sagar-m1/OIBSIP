package com.exampro.ui;

import com.exampro.model.User;
import com.exampro.service.ServiceException;
import com.exampro.service.UserService;
import com.exampro.util.DateTimeUtil;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class StudentManagementPanel extends JPanel {

    private final UserService userService;
    private final Runnable onDataChanged;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private List<User> allStudents = new ArrayList<>();
    private List<User> filteredStudents = new ArrayList<>();

    public StudentManagementPanel(Runnable onDataChanged) {
        this.userService = new UserService();
        this.onDataChanged = onDataChanged;
        initUI();
        refreshData();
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
        JLabel title = new JLabel("Student Management");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("View registered students, manage account status, and inspect attempt history");
        subtitle.setFont(ThemeUtil.FONT_BODY);
        subtitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        titleBox.add(title);
        titleBox.add(subtitle);
        top.add(titleBox, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        txtSearch = ThemeUtil.createTextField();
        txtSearch.setPreferredSize(new Dimension(260, 36));
        JButton btnSearch = ThemeUtil.createSecondaryButton("Search");
        btnSearch.addActionListener(e -> applyFilter());
        txtSearch.addActionListener(e -> applyFilter());
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);
        JButton btnHistory = ThemeUtil.createPrimaryButton("View Exam History");
        btnHistory.addActionListener(e -> viewSelectedHistory());
        JButton btnActivate = ThemeUtil.createSuccessButton("Activate");
        btnActivate.addActionListener(e -> toggleActive(true));
        JButton btnDeactivate = ThemeUtil.createWarningButton("Deactivate");
        btnDeactivate.addActionListener(e -> toggleActive(false));
        JButton btnDelete = ThemeUtil.createDangerButton("Delete");
        btnDelete.addActionListener(e -> deleteSelected());

        actionPanel.add(btnHistory);
        actionPanel.add(btnActivate);
        actionPanel.add(btnDeactivate);
        actionPanel.add(btnDelete);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Full Name", "Username", "Email", "Phone", "Status", "Registered At"};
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
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeUtil.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            allStudents = userService.getAllStudents();
            applyFilter();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void applyFilter() {
        String q = txtSearch.getText().trim().toLowerCase();
        filteredStudents = new ArrayList<>();
        tableModel.setRowCount(0);
        for (User u : allStudents) {
            if (q.isEmpty()
                    || u.getFullName().toLowerCase().contains(q)
                    || u.getUsername().toLowerCase().contains(q)
                    || u.getEmail().toLowerCase().contains(q)) {
                filteredStudents.add(u);
                tableModel.addRow(new Object[]{
                        u.getId(),
                        u.getFullName(),
                        u.getUsername(),
                        u.getEmail(),
                        u.getPhone() != null ? u.getPhone() : "-",
                        u.isActive() ? "ACTIVE" : "INACTIVE",
                        DateTimeUtil.formatDateTime(u.getCreatedAt())
                });
            }
        }
    }

    private User getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= filteredStudents.size()) {
            ThemeUtil.showError(this, "Please select a student from the table.");
            return null;
        }
        return filteredStudents.get(row);
    }

    private void viewSelectedHistory() {
        User sel = getSelectedStudent();
        if (sel != null) {
            new HistoryFrame(sel.getId(), sel.getFullName()).setVisible(true);
        }
    }

    private void toggleActive(boolean active) {
        User sel = getSelectedStudent();
        if (sel == null) return;
        try {
            userService.setUserActive(sel.getId(), active);
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        User sel = getSelectedStudent();
        if (sel == null) return;
        if (!ThemeUtil.showConfirm(this, "Delete Student",
                "Delete student '" + sel.getFullName() + "'? All their attempts and results will be removed.")) {
            return;
        }
        try {
            userService.deleteUser(sel.getId());
            refreshData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }
}
