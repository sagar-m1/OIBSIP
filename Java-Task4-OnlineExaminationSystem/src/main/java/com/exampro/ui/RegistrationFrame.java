package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.service.AuthenticationService;
import com.exampro.service.ServiceException;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistrationFrame extends JFrame {

    private final AuthenticationService authService;

    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtUsername;
    private JTextField txtPhone;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnRegister;

    public RegistrationFrame() {
        this.authService = new AuthenticationService();
        initUI();
    }

    private void initUI() {
        setTitle(AppConfig.APP_NAME + " - Student Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 700);
        setMinimumSize(new Dimension(520, 640));
        setLocationRelativeTo(null);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ThemeUtil.BG_MAIN);
        wrapper.setBorder(new EmptyBorder(24, 32, 24, 32));

        JPanel card = ThemeUtil.createCardPanel();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Student Registration");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Create your ExamPro student account to attempt examinations");
        subtitle.setFont(ThemeUtil.FONT_BODY);
        subtitle.setForeground(ThemeUtil.TEXT_SECONDARY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(subtitle, gbc);

        int row = 2;
        txtFullName = ThemeUtil.createTextField();
        row = addField(card, gbc, row, "Full Name *", txtFullName);

        txtEmail = ThemeUtil.createTextField();
        row = addField(card, gbc, row, "Email Address *", txtEmail);

        txtUsername = ThemeUtil.createTextField();
        row = addField(card, gbc, row, "Username *", txtUsername);

        txtPhone = ThemeUtil.createTextField();
        row = addField(card, gbc, row, "Phone Number (Optional)", txtPhone);

        txtPassword = ThemeUtil.createPasswordField();
        row = addField(card, gbc, row, "Password *", txtPassword);

        JLabel passHint = new JLabel("Min 8 chars with uppercase, lowercase, digit, and special character");
        passHint.setFont(ThemeUtil.FONT_SMALL);
        passHint.setForeground(ThemeUtil.TEXT_SECONDARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(-6, 0, 10, 0);
        card.add(passHint, gbc);

        txtConfirmPassword = ThemeUtil.createPasswordField();
        row = addField(card, gbc, row, "Confirm Password *", txtConfirmPassword);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setOpaque(false);

        JButton btnBack = ThemeUtil.createSecondaryButton("Back to Login");
        btnBack.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        btnRegister = ThemeUtil.createPrimaryButton("Create Account");
        btnRegister.addActionListener(e -> handleRegister());

        btnPanel.add(btnBack);
        btnPanel.add(btnRegister);

        gbc.gridy = row;
        gbc.insets = new Insets(12, 0, 0, 0);
        card.add(btnPanel, gbc);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        wrapper.add(scroll, BorderLayout.CENTER);

        setContentPane(wrapper);
        getRootPane().setDefaultButton(btnRegister);
    }

    private int addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(ThemeUtil.FONT_BODY_BOLD);
        label.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(label, gbc);

        field.setPreferredSize(new Dimension(0, 38));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(field, gbc);
        return row;
    }

    private void handleRegister() {
        String fullName = txtFullName.getText();
        String email = txtEmail.getText();
        String username = txtUsername.getText();
        String phone = txtPhone.getText();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());

        try {
            authService.registerStudent(fullName, email, username, password, confirmPassword, phone);
            ThemeUtil.showInfo(this, "Registration successful! You can now sign in with your credentials.");
            dispose();
            new LoginFrame().setVisible(true);
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }
}
