
package com.oasis.reservation.ui;

import com.oasis.reservation.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private final User user;

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("Online Reservation System | Dashboard");
        setSize(1000, 720);
        setMinimumSize(new Dimension(850, 620));

        UiTheme.configureFrame(this);
        buildInterface();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createMainContent(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(23, 37, 84));
        header.setBorder(new EmptyBorder(22, 34, 22, 34));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("ONLINE RESERVATIONS");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 19));
        brand.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Your journey begins here");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tagline.setForeground(new Color(203, 213, 225));

        brandPanel.add(brand);
        brandPanel.add(Box.createVerticalStrut(5));
        brandPanel.add(tagline);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(51, 65, 105));
        logoutButton.setOpaque(true);
        logoutButton.setContentAreaFilled(true);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 116, 139)),
                new EmptyBorder(10, 20, 10, 20)
        ));
        logoutButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        logoutButton.addActionListener(e -> handleLogout());

        header.add(brandPanel, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 25));
        content.setBackground(UiTheme.BACKGROUND);
        content.setBorder(new EmptyBorder(32, 38, 25, 38));

        JPanel welcomePanel = new JPanel();
        welcomePanel.setOpaque(false);
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));

        JLabel heading = UiTheme.title("Reservation Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));

        JLabel welcome = new JLabel(
                "Welcome back, " + user.getFullName()
        );
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        welcome.setForeground(UiTheme.MUTED);

        JLabel instruction = new JLabel(
                "What would you like to do today?"
        );
        instruction.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instruction.setForeground(UiTheme.MUTED);

        welcomePanel.add(heading);
        welcomePanel.add(Box.createVerticalStrut(9));
        welcomePanel.add(welcome);
        welcomePanel.add(Box.createVerticalStrut(5));
        welcomePanel.add(instruction);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setOpaque(false);

        cardsPanel.add(createFeatureCard(
                "01",
                "Book a Ticket",
                "Find available trains, choose your journey date "
                        + "and reserve your seat.",
                "Search Trains",
                () -> openScreen(new ReservationFrame(user))
        ));

        cardsPanel.add(createFeatureCard(
                "02",
                "PNR Enquiry",
                "Retrieve reservation details using your "
                        + "Passenger Name Record number.",
                "Check PNR",
                () -> openScreen(new EnquiryFrame(user))
        ));

        cardsPanel.add(createFeatureCard(
                "03",
                "Cancel Ticket",
                "Submit a cancellation request for an existing "
                        + "confirmed reservation.",
                "Cancel Reservation",
                () -> openScreen(new CancellationFrame(user))
        ));

        cardsPanel.add(createFeatureCard(
                "04",
                "My Reservations",
                "View the reservations associated with "
                        + "your account.",
                "View Reservations",
                () -> openScreen(new MyReservationsFrame(user))
        ));

        content.add(welcomePanel, BorderLayout.NORTH);
        content.add(cardsPanel, BorderLayout.CENTER);

        return content;
    }

    private JPanel createFeatureCard(
            String number,
            String title,
            String description,
            String buttonText,
            Runnable action
    ) {
        JPanel card = UiTheme.cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(22, 24, 22, 24)
        ));

        JLabel numberLabel = new JLabel("SERVICE  " + number);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        numberLabel.setForeground(UiTheme.PRIMARY);
        numberLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titleLabel.setForeground(UiTheme.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descriptionArea = new JTextArea(description);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriptionArea.setForeground(UiTheme.MUTED);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);
        descriptionArea.setOpaque(false);
        descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton actionButton = UiTheme.primaryButton(buttonText);
        actionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionButton.addActionListener(e -> action.run());

        card.add(numberLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(descriptionArea);
        card.add(Box.createVerticalGlue());
        card.add(actionButton);

        return card;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiTheme.BACKGROUND);
        footer.setBorder(new EmptyBorder(8, 20, 18, 20));

        JLabel footerText = new JLabel(
                "Online Reservation System  |  Demonstration Application"
        );
        footerText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerText.setForeground(UiTheme.MUTED);
        footerText.setHorizontalAlignment(SwingConstants.CENTER);

        footer.add(footerText, BorderLayout.CENTER);

        return footer;
    }

    private void openScreen(JFrame screen) {
        screen.setVisible(true);
        dispose();
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
