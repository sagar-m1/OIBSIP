package com.exampro.ui;

import com.exampro.config.AppConfig;
import com.exampro.model.User;
import com.exampro.service.AuthenticationService;
import com.exampro.service.ServiceException;
import com.exampro.util.ThemeUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthenticationService authService;
    private JTextField txtIdentifier;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JButton btnLogin;

    public LoginFrame() {
        this.authService = new AuthenticationService();
        initUI();
    }

    private void initUI() {
        setTitle(AppConfig.APP_NAME + " - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(createBrandPanel());
        root.add(createFormPanel());

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ThemeUtil.SIDEBAR_BG);
        panel.setBorder(new EmptyBorder(48, 40, 48, 40));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel badge = new JLabel("ONLINE EXAMINATION SYSTEM");
        badge.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 11));
        badge.setForeground(new Color(96, 165, 250));

        JLabel title = new JLabel(AppConfig.APP_NAME);
        title.setFont(new Font(ThemeUtil.FONT_FAMILY, Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(8, 0, 8, 0));

        JLabel subtitle = new JLabel("<html><body style='width: 280px;'>"
                + "A secure, timed computer-based examination platform for students and administrators."
                + "</body></html>");
        subtitle.setFont(ThemeUtil.FONT_BODY);
        subtitle.setForeground(new Color(203, 213, 225));

        top.add(badge);
        top.add(title);
        top.add(subtitle);
        top.add(Box.createVerticalStrut(32));

        String[] features = {
                "• Role-based Admin & Student workspaces",
                "• Live countdown timer with auto-submission",
                "• Question palette & mark-for-review support",
                "• Instant evaluation & detailed result review",
                "• BCrypt-secured authentication"
        };
        for (String f : features) {
            JLabel lbl = new JLabel(f);
            lbl.setFont(ThemeUtil.FONT_BODY);
            lbl.setForeground(new Color(226, 232, 240));
            lbl.setBorder(new EmptyBorder(5, 0, 5, 0));
            top.add(lbl);
        }

        JLabel footer = new JLabel("Version " + AppConfig.APP_VERSION + " • Java 21 + MySQL 8");
        footer.setFont(ThemeUtil.FONT_SMALL);
        footer.setForeground(ThemeUtil.TEXT_MUTED);

        panel.add(top, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(ThemeUtil.BG_CARD);
        container.setBorder(new EmptyBorder(40, 45, 40, 45));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(ThemeUtil.FONT_TITLE);
        heading.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        container.add(heading, gbc);

        JLabel subHeading = new JLabel("Sign in to your ExamPro account");
        subHeading.setFont(ThemeUtil.FONT_BODY);
        subHeading.setForeground(ThemeUtil.TEXT_SECONDARY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 24, 0);
        container.add(subHeading, gbc);

        JLabel lblUser = new JLabel("Username or Email");
        lblUser.setFont(ThemeUtil.FONT_BODY_BOLD);
        lblUser.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        container.add(lblUser, gbc);

        txtIdentifier = ThemeUtil.createTextField();
        txtIdentifier.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 16, 0);
        container.add(txtIdentifier, gbc);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(ThemeUtil.FONT_BODY_BOLD);
        lblPass.setForeground(ThemeUtil.TEXT_PRIMARY);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        container.add(lblPass, gbc);

        txtPassword = ThemeUtil.createPasswordField();
        txtPassword.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        container.add(txtPassword, gbc);

        chkShowPassword = new JCheckBox("Show password");
        chkShowPassword.setFont(ThemeUtil.FONT_SMALL);
        chkShowPassword.setForeground(ThemeUtil.TEXT_SECONDARY);
        chkShowPassword.setOpaque(false);
        char defaultEcho = txtPassword.getEchoChar();
        chkShowPassword.addActionListener(e ->
                txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEcho));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 20, 0);
        container.add(chkShowPassword, gbc);

        btnLogin = ThemeUtil.createPrimaryButton("Sign In");
        btnLogin.setPreferredSize(new Dimension(0, 42));
        btnLogin.addActionListener(e -> handleLogin());
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 14, 0);
        container.add(btnLogin, gbc);

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        registerRow.setOpaque(false);
        JLabel lblNoAcc = new JLabel("New student?");
        lblNoAcc.setFont(ThemeUtil.FONT_BODY);
        lblNoAcc.setForeground(ThemeUtil.TEXT_SECONDARY);

        JButton btnGoRegister = new JButton("Create an Account");
        btnGoRegister.setFont(ThemeUtil.FONT_BODY_BOLD);
        btnGoRegister.setForeground(ThemeUtil.PRIMARY);
        btnGoRegister.setBorderPainted(false);
        btnGoRegister.setContentAreaFilled(false);
        btnGoRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnGoRegister.addActionListener(e -> {
            dispose();
            new RegistrationFrame().setVisible(true);
        });
        registerRow.add(lblNoAcc);
        registerRow.add(btnGoRegister);

        gbc.gridy = 8;
        gbc.insets = new Insets(4, 0, 16, 0);
        container.add(registerRow, gbc);

        JLabel demoHint = new JLabel("<html><center><span style='color:#64748B;font-size:11px;'>"
                + "Default Admin: <b>admin</b> / <b>Admin@123</b> &nbsp;|&nbsp; "
                + "Student: <b>student</b> / <b>Student@123</b></span></center></html>", SwingConstants.CENTER);
        gbc.gridy = 9;
        gbc.insets = new Insets(8, 0, 0, 0);
        container.add(demoHint, gbc);

        return container;
    }

    private void handleLogin() {
        String identifier = txtIdentifier.getText();
        String password = new String(txtPassword.getPassword());

        try {
            User user = authService.login(identifier, password);
            dispose();
            if (user.getRole() == User.Role.ADMIN) {
                new AdminDashboard().setVisible(true);
            } else {
                new StudentDashboard().setVisible(true);
            }
        } catch (ServiceException ex) {
            ThemeUtil.showError(this, ex.getMessage());
        }
    }
}
