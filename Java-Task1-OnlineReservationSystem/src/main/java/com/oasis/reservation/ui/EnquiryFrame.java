
package com.oasis.reservation.ui;

import com.oasis.reservation.model.ReservationDetails;
import com.oasis.reservation.model.User;
import com.oasis.reservation.service.ReservationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class EnquiryFrame extends JFrame {

    private final User user;
    private final ReservationService reservationService;

    private JTextField pnrField;
    private JTextArea resultArea;

    public EnquiryFrame(User user) {
        this.user = user;
        this.reservationService = new ReservationService();

        setTitle("Online Reservation System - PNR Enquiry");
        setSize(700, 650);
        UiTheme.configureFrame(this);

        buildInterface();
    }

    private void buildInterface() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(UiTheme.BACKGROUND);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        header.add(UiTheme.title("PNR Enquiry"), BorderLayout.WEST);

        JButton backButton = UiTheme.secondaryButton("Back to Dashboard");
        backButton.addActionListener(e -> goBack());

        header.add(backButton, BorderLayout.EAST);

        JPanel content = UiTheme.cardPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel description = UiTheme.label(
                "Enter your PNR number to view ticket details."
        );

        pnrField = UiTheme.textField(20);

        JButton searchButton = UiTheme.primaryButton("Check PNR");
        searchButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchButton.addActionListener(e -> searchPNR());

        resultArea = new JTextArea(18, 40);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        resultArea.setText("Ticket details will appear here.");

        content.add(description);
        content.add(Box.createVerticalStrut(12));
        content.add(pnrField);
        content.add(Box.createVerticalStrut(15));
        content.add(searchButton);
        content.add(Box.createVerticalStrut(20));
        content.add(new JScrollPane(resultArea));

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        setContentPane(main);
    }

    private void searchPNR() {

        String pnr = pnrField.getText().trim();

        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a PNR number.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            ReservationDetails details =
                    reservationService.getTicketDetails(pnr);

            if (details == null) {
                resultArea.setText("No reservation found for PNR: " + pnr);
                return;
            }

            String result = """
                    =========================================
                         ONLINE RESERVATION SYSTEM
                    =========================================

                    PNR NUMBER       : %s

                    PASSENGER DETAILS
                    -----------------------------------------
                    Passenger Name   : %s
                    Passenger Age    : %d

                    JOURNEY DETAILS
                    -----------------------------------------
                    Train Number     : %s
                    Train Name       : %s
                    Source           : %s
                    Destination      : %s
                    Journey Date     : %s
                    Departure Time   : %s
                    Arrival Time     : %s
                    Travel Class     : %s

                    BOOKING DETAILS
                    -----------------------------------------
                    Booking Status   : %s
                    Booking Time     : %s

                    =========================================
                    """.formatted(
                    details.getPnr(),
                    details.getPassengerName(),
                    details.getAge(),
                    details.getTrainNumber(),
                    details.getTrainName(),
                    details.getSource(),
                    details.getDestination(),
                    details.getJourneyDate(),
                    details.getDepartureTime(),
                    details.getArrivalTime(),
                    details.getTravelClass(),
                    details.getBookingStatus(),
                    details.getBookingTime()
            );

            resultArea.setText(result);
            resultArea.setCaretPosition(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to retrieve reservation details.\n" + e.getMessage(),
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void goBack() {
        new DashboardFrame(user).setVisible(true);
        dispose();
    }
}
