
package com.oasis.reservation.ui;

import com.oasis.reservation.model.User;
import com.oasis.reservation.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private final AuthService authService;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        authService = new AuthService();

        setTitle("Online Reservation System | Sign In");
        setSize(560, 680);
        setMinimumSize(new Dimension(500, 620));

        UiTheme.configureFrame(this);
        buildInterface();
    }

    private void buildInterface() {
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(UiTheme.BACKGROUND);
        background.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(410, 530));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(30, 34, 30, 34)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);

        JLabel brand = new JLabel(
                "ONLINE RESERVATIONS",
                SwingConstants.CENTER
        );
        brand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        brand.setForeground(UiTheme.PRIMARY);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(brand, gbc);

        JLabel heading = UiTheme.title("Welcome Back");
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(heading, gbc);

        JLabel subtitle = UiTheme.mutedLabel(
                "Sign in to manage your train reservations"
        );
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 32, 0);
        card.add(subtitle, gbc);

        JLabel usernameLabel = createFieldLabel("Username");

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(usernameLabel, gbc);

        usernameField = UiTheme.textField(20);
        usernameField.setPreferredSize(new Dimension(320, 44));

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(usernameField, gbc);

        JLabel passwordLabel = createFieldLabel("Password");

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(passwordLabel, gbc);

        passwordField = UiTheme.passwordField(20);
        passwordField.setPreferredSize(new Dimension(320, 44));

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 28, 0);
        card.add(passwordField, gbc);

        JButton loginButton = UiTheme.primaryButton("Sign In");
        loginButton.setPreferredSize(new Dimension(320, 46));
        loginButton.addActionListener(e -> handleLogin());

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(loginButton, gbc);

        JSeparator separator = new JSeparator();
        separator.setForeground(UiTheme.BORDER);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(separator, gbc);

        JLabel registerText = UiTheme.mutedLabel(
                "New to Online Reservations?"
        );
        registerText.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(registerText, gbc);

        JButton registerButton =
                UiTheme.secondaryButton("Create an Account");

        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(registerButton, gbc);

        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        background.add(card);
        setContentPane(background);

        getRootPane().setDefaultButton(loginButton);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = UiTheme.label(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        try {
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter both username and password.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            User user = authService.login(username, password);

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
                return;
            }

            new DashboardFrame(user).setVisible(true);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to log in. Please check the database connection.\n"
                            + e.getMessage(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }
}
