package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.User;
import com.exampro.service.ServiceException;
import com.exampro.service.UserService;
import com.exampro.util.DateTimeUtil;
import com.exampro.util.SessionManager;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ProfileFrame extends JFrame {

    private final UserService userService;
    private final Runnable onProfileUpdated;

    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JPasswordField txtCurrentPassword;
    private JPasswordField txtNewPassword;
    private JPasswordField txtConfirmNewPassword;

    public ProfileFrame(Runnable onProfileUpdated) {
        this.userService = new UserService();
        this.onProfileUpdated = onProfileUpdated;
        initUI();
    }

    public ProfileFrame() {
        this(null);
    }

    private void initUI() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            dispose();
            return;
        }

        setTitle(AppConfig.APP_NAME + " - My Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(620, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(ThemeUtil.BG_MAIN);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("My Profile");
        title.setFont(ThemeUtil.FONT_TITLE);
        title.setForeground(ThemeUtil.TEXT_PRIMARY);
        JLabel meta = new JLabel("@" + user.getUsername() + "  •  Role: " + user.getRole().name() +
                "  •  Member since " + DateTimeUtil.formatDate(user.getCreatedAt()));
        meta.setFont(ThemeUtil.FONT_BODY);
        meta.setForeground(ThemeUtil.TEXT_SECONDARY);
        header.add(title, BorderLayout.NORTH);
        header.add(meta, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel cards = new JPanel();
        cards.setOpaque(false);
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));

        // Card 1: Account Details
        JPanel profileCard = ThemeUtil.createCardPanel();
        profileCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel pTitle = new JLabel("Account Information");
        pTitle.setFont(ThemeUtil.FONT_HEADING);
        pTitle.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        profileCard.add(pTitle, gbc);

        txtFullName = ThemeUtil.createTextField();
        txtFullName.setText(user.getFullName());
        int row = addLabeledField(profileCard, gbc, 1, "Full Name", txtFullName);

        txtEmail = ThemeUtil.createTextField();
        txtEmail.setText(user.getEmail());
        row = addLabeledField(profileCard, gbc, row, "Email Address", txtEmail);

        txtPhone = ThemeUtil.createTextField();
        txtPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        row = addLabeledField(profileCard, gbc, row, "Phone Number", txtPhone);

        JButton btnSaveProfile = ThemeUtil.createPrimaryButton("Save Profile Changes");
        btnSaveProfile.addActionListener(e -> handleSaveProfile());
        gbc.gridy = row;
        gbc.insets = new Insets(8, 0, 0, 0);
        profileCard.add(btnSaveProfile, gbc);

        cards.add(profileCard);
        cards.add(Box.createVerticalStrut(16));

        // Card 2: Change Password
        JPanel passCard = ThemeUtil.createCardPanel();
        passCard.setLayout(new GridBagLayout());
        GridBagConstraints pgbc = new GridBagConstraints();
        pgbc.gridx = 0;
        pgbc.fill = GridBagConstraints.HORIZONTAL;
        pgbc.weightx = 1.0;

        JLabel passTitle = new JLabel("Change Password");
        passTitle.setFont(ThemeUtil.FONT_HEADING);
        passTitle.setForeground(ThemeUtil.TEXT_PRIMARY);
        pgbc.gridy = 0;
        pgbc.insets = new Insets(0, 0, 14, 0);
        passCard.add(passTitle, pgbc);

        txtCurrentPassword = ThemeUtil.createPasswordField();
        int prow = addLabeledField(passCard, pgbc, 1, "Current Password", txtCurrentPassword);

        txtNewPassword = ThemeUtil.createPasswordField();
        prow = addLabeledField(passCard, pgbc, prow, "New Password", txtNewPassword);

        txtConfirmNewPassword = ThemeUtil.createPasswordField();
        prow = addLabeledField(passCard, pgbc, prow, "Confirm New Password", txtConfirmNewPassword);

        JButton btnChangePass = ThemeUtil.createSuccessButton("Update Password");
        btnChangePass.addActionListener(e -> handleChangePassword());
        pgbc.gridy = prow;
        pgbc.insets = new Insets(8, 0, 0, 0);
        passCard.add(btnChangePass, pgbc);

        cards.add(passCard);

        JScrollPane scroll = new JScrollPane(cards);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    private int addLabeledField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeUtil.FONT_BODY_BOLD);
        lbl.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(lbl, gbc);

        field.setPreferredSize(new Dimension(0, 36));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(field, gbc);
        return row;
    }

    private void handleSaveProfile() {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            return;
        }
        try {
            userService.updateProfile(current.getId(), txtFullName.getText(), txtEmail.getText(), txtPhone.getText());
            ThemeUtil.showInfo(this, "Profile updated successfully.");
            if (onProfileUpdated != null) {
                onProfileUpdated.run();
            }
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }

    private void handleChangePassword() {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            return;
        }
        try {
            userService.changePassword(
                    current.getId(),
                    new String(txtCurrentPassword.getPassword()),
                    new String(txtNewPassword.getPassword()),
                    new String(txtConfirmNewPassword.getPassword())
            );
            txtCurrentPassword.setText("");
            txtNewPassword.setText("");
            txtConfirmNewPassword.setText("");
            ThemeUtil.showInfo(this, "Password changed successfully.");
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }
}
