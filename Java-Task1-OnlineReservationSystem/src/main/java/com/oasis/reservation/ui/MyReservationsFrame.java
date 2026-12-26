
package com.oasis.reservation.ui;

import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.model.User;
import com.oasis.reservation.service.ReservationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyReservationsFrame extends JFrame {

    private final User user;
    private final ReservationService reservationService;

    private DefaultTableModel tableModel;
    private JTable reservationsTable;

    public MyReservationsFrame(User user) {
        this.user = user;
        this.reservationService = new ReservationService();

        setTitle("Online Reservation System - My Reservations");
        setSize(900, 550);
        UiTheme.configureFrame(this);

        buildInterface();
        loadReservations();
    }

    private void buildInterface() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(UiTheme.BACKGROUND);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        header.add(UiTheme.title("My Reservations"), BorderLayout.WEST);

        JButton backButton = UiTheme.secondaryButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            new DashboardFrame(user).setVisible(true);
            dispose();
        });

        header.add(backButton, BorderLayout.EAST);

        String[] columns = {
                "PNR",
                "Passenger Name",
                "Age",
                "Inventory ID",
                "Booking Status",
                "Booking Time"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationsTable = new JTable(tableModel);
        reservationsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        reservationsTable.setRowHeight(30);
        reservationsTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));

        JButton refreshButton = UiTheme.primaryButton("Refresh Reservations");
        refreshButton.addActionListener(e -> loadReservations());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refreshButton);

        main.add(header, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void loadReservations() {

        try {
            List<Reservation> reservations =
                    reservationService.getMyReservations(user.getId());

            tableModel.setRowCount(0);

            if (reservations == null || reservations.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "You have not made any reservations yet.",
                        "My Reservations",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            for (Reservation reservation : reservations) {
                tableModel.addRow(new Object[]{
                        reservation.getPnr(),
                        reservation.getPassengerName(),
                        reservation.getAge(),
                        reservation.getInventoryId(),
                        reservation.getBookingStatus(),
                        reservation.getBookingTime()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load reservations.\n" + e.getMessage(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
