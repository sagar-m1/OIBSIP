
package com.oasis.reservation.ui;

import com.oasis.reservation.model.User;
import com.oasis.reservation.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

public class RegisterFrame extends JFrame {

    private final AuthService authService;

    private JTextField fullNameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterFrame() {
        authService = new AuthService();

        setTitle("Online Reservation System | Create Account");
        setSize(570, 760);
        setMinimumSize(new Dimension(500, 650));

        UiTheme.configureFrame(this);
        buildInterface();
    }

    private void buildInterface() {

        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(UiTheme.BACKGROUND);
        backgroundPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(410, 610));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(30, 34, 30, 34)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);

        JLabel brand = new JLabel("ONLINE RESERVATIONS");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        brand.setForeground(UiTheme.PRIMARY);
        brand.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel heading = UiTheme.title("Create Account");
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = UiTheme.mutedLabel(
                "Create your account to start booking journeys"
        );
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 0;
        card.add(brand, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(14, 0, 0, 0);
        card.add(heading, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(subtitle, gbc);

        fullNameField = UiTheme.textField(20);
        usernameField = UiTheme.textField(20);
        passwordField = UiTheme.passwordField(20);
        confirmPasswordField = UiTheme.passwordField(20);

        addField(card, gbc, 3, "Full Name", fullNameField);
        addField(card, gbc, 5, "Username", usernameField);
        addField(card, gbc, 7, "Password", passwordField);
        addField(card, gbc, 9, "Confirm Password", confirmPasswordField);

        JButton registerButton = UiTheme.primaryButton("Create Account");
        registerButton.setPreferredSize(new Dimension(0, 46));
        registerButton.addActionListener(e -> handleRegistration());

        gbc.gridy = 11;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(registerButton, gbc);

        JSeparator separator = new JSeparator();
        separator.setForeground(UiTheme.BORDER);

        gbc.gridy = 12;
        gbc.insets = new Insets(18, 0, 16, 0);
        card.add(separator, gbc);

        JLabel loginText = UiTheme.mutedLabel(
                "Already have an account?"
        );
        loginText.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 13;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(loginText, gbc);

        JButton backButton = UiTheme.secondaryButton("Back to Sign In");
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        gbc.gridy = 14;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(backButton, gbc);

        GridBagConstraints backgroundGbc = new GridBagConstraints();
        backgroundGbc.gridx = 0;
        backgroundGbc.gridy = 0;
        backgroundGbc.anchor = GridBagConstraints.CENTER;

        backgroundPanel.add(card, backgroundGbc);

        JScrollPane scrollPane = new JScrollPane(backgroundPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(UiTheme.BACKGROUND);
        scrollPane.getViewport().setBackground(UiTheme.BACKGROUND);
        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        setContentPane(scrollPane);
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String labelText,
            JTextField field
    ) {

        JLabel label = UiTheme.label(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setHorizontalAlignment(SwingConstants.LEFT);

        field.setPreferredSize(new Dimension(0, 44));

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = row;
        gbc.insets = new Insets(22, 0, 7, 0);
        panel.add(label, gbc);

        gbc.gridy = row + 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(field, gbc);
    }

    private void handleRegistration() {

        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();

        char[] passwordChars = passwordField.getPassword();
        char[] confirmChars = confirmPasswordField.getPassword();

        String password = new String(passwordChars);
        String confirmPassword = new String(confirmChars);

        try {

            if (fullName.isEmpty() || username.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please complete all fields.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (username.length() < 4) {
                JOptionPane.showMessageDialog(
                        this,
                        "Username must contain at least 4 characters.",
                        "Invalid Username",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (password.length() < 6) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password must contain at least 6 characters.",
                        "Weak Password",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Passwords do not match.",
                        "Password Mismatch",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            User registered = authService.register(
                    username,
                    password,
                    fullName
            );

            if (registered != null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Your account has been created successfully.",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                new LoginFrame().setVisible(true);
                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Registration could not be completed. "
                                + "The username may already exist.",
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Registration failed.\n" + e.getMessage(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmChars, '\0');
        }
    }
}
