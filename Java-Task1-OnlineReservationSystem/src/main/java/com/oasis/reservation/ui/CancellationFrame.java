
package com.oasis.reservation.ui;

import com.oasis.reservation.model.User;
import com.oasis.reservation.service.ReservationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CancellationFrame extends JFrame {

    private final User user;
    private final ReservationService reservationService;

    private JTextField pnrField;

    public CancellationFrame(User user) {
        this.user = user;
        this.reservationService = new ReservationService();

        setTitle("Online Reservation System | Cancel Ticket");
        setSize(720, 480);
        setMinimumSize(new Dimension(600, 420));

        UiTheme.configureFrame(this);
        buildInterface();
    }

    private void buildInterface() {
        JPanel main = new JPanel(new BorderLayout(22, 25));
        main.setBackground(UiTheme.BACKGROUND);
        main.setBorder(new EmptyBorder(28, 32, 30, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(
                headingPanel,
                BoxLayout.Y_AXIS
        ));

        JLabel heading = UiTheme.title("Cancel Reservation");
        JLabel subtitle = UiTheme.mutedLabel(
                "Manage an existing ticket reservation"
        );

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(6));
        headingPanel.add(subtitle);

        JButton backButton = UiTheme.secondaryButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            new DashboardFrame(user).setVisible(true);
            dispose();
        });

        header.add(headingPanel, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        JPanel card = UiTheme.cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(28, 30, 28, 30)
        ));

        JLabel sectionTitle = UiTheme.sectionTitle("Ticket Cancellation");
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel information = new JLabel(
                "<html>Enter the PNR number of the reservation you want to cancel."
                        + "<br>Only your own confirmed reservations can be cancelled.</html>"
        );
        information.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        information.setForeground(UiTheme.MUTED);
        information.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pnrLabel = UiTheme.label("PNR Number");
        pnrLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnrLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnrField = UiTheme.textField(20);
        pnrField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        pnrField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cancelButton = createDangerButton("Cancel Ticket");
        cancelButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        cancelButton.addActionListener(e -> cancelTicket());

        card.add(sectionTitle);
        card.add(Box.createVerticalStrut(10));
        card.add(information);
        card.add(Box.createVerticalStrut(28));
        card.add(pnrLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(pnrField);
        card.add(Box.createVerticalStrut(24));
        card.add(cancelButton);

        main.add(header, BorderLayout.NORTH);
        main.add(card, BorderLayout.CENTER);

        setContentPane(main);
    }

    private JButton createDangerButton(String text) {
        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(UiTheme.DANGER);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.DANGER),
                new EmptyBorder(11, 20, 11, 20)
        ));
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(185, 28, 28));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(UiTheme.DANGER);
            }
        });

        return button;
    }

    private void cancelTicket() {
        String pnr = pnrField.getText().trim();

        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a PNR number.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel ticket " + pnr + "?\n"
                        + "This action cannot be undone.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean cancelled = reservationService.cancelTicket(
                    pnr,
                    user.getId()
            );

            if (cancelled) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ticket cancelled successfully.\nPNR: " + pnr,
                        "Cancellation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                pnrField.setText("");

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Cancellation failed. Check whether the PNR exists, "
                                + "belongs to your account, and is still confirmed.",
                        "Cancellation Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to cancel ticket.\n" + e.getMessage(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
