
package com.oasis.reservation.ui;

import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.model.Train;
import com.oasis.reservation.model.TrainClassInventory;
import com.oasis.reservation.model.TrainSearchResult;
import com.oasis.reservation.model.User;
import com.oasis.reservation.service.ReservationService;
import com.oasis.reservation.service.TrainSearchService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReservationFrame extends JFrame {

    private final User user;
    private final TrainSearchService trainSearchService;
    private final ReservationService reservationService;

    private JTextField sourceField;
    private JTextField destinationField;
    private JTextField journeyDateField;

    private JComboBox<TrainSearchResult> trainComboBox;
    private JComboBox<TrainClassInventory> classComboBox;

    private JTextField passengerNameField;
    private JTextField passengerAgeField;

    private JLabel trainInformationLabel;
    private JLabel availabilityLabel;

    public ReservationFrame(User user) {
        this.user = user;
        this.trainSearchService = new TrainSearchService();
        this.reservationService = new ReservationService();

        setTitle("Online Reservation System - Book Ticket");
        setSize(850, 720);
        UiTheme.configureFrame(this);

        buildInterface();
    }

    private void buildInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UiTheme.BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel heading = UiTheme.title("Book Your Ticket");

        JButton backButton = UiTheme.secondaryButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            new DashboardFrame(user).setVisible(true);
            dispose();
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        JPanel content = new JPanel();
        content.setBackground(UiTheme.WHITE);
        content.setBorder(new EmptyBorder(22, 25, 22, 25));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(sectionTitle("1. Search Trains"));
        content.add(Box.createVerticalStrut(15));

        sourceField = UiTheme.textField(15);
        destinationField = UiTheme.textField(15);
        journeyDateField = UiTheme.textField(15);
        journeyDateField.setText(LocalDate.now().plusDays(1).toString());

        content.add(createInputRow("Source", sourceField));
        content.add(Box.createVerticalStrut(12));
        content.add(createInputRow("Destination", destinationField));
        content.add(Box.createVerticalStrut(12));
        content.add(createInputRow("Journey Date (YYYY-MM-DD)", journeyDateField));
        content.add(Box.createVerticalStrut(15));

        JButton searchButton = UiTheme.primaryButton("Search Trains");
        searchButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchButton.addActionListener(e -> searchTrains());

        content.add(searchButton);
        content.add(Box.createVerticalStrut(25));

        content.add(sectionTitle("2. Select Train and Class"));
        content.add(Box.createVerticalStrut(12));

        trainComboBox = new JComboBox<>();
        trainComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        trainComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        trainComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        trainComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof TrainSearchResult result) {
                    Train train = result.getTrain();
                    setText(
                            train.getTrainNumber() + " - "
                                    + train.getTrainName() + " | "
                                    + train.getSource() + " to "
                                    + train.getDestination() + " | "
                                    + train.getDepartureTime()
                    );
                }

                return this;
            }
        });

        content.add(trainComboBox);
        content.add(Box.createVerticalStrut(10));

        trainInformationLabel = new JLabel("Search and select a train.");
        trainInformationLabel.setForeground(UiTheme.MUTED);
        content.add(trainInformationLabel);

        content.add(Box.createVerticalStrut(12));

        classComboBox = new JComboBox<>();
        classComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        classComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        classComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        classComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof TrainClassInventory inventory) {
                    setText(
                            inventory.getTravelClass()
                                    + " | Available seats: "
                                    + inventory.getAvailableSeats()
                    );
                }

                return this;
            }
        });

        content.add(classComboBox);
        content.add(Box.createVerticalStrut(8));

        availabilityLabel = new JLabel("Available seats will appear here.");
        availabilityLabel.setForeground(UiTheme.MUTED);
        content.add(availabilityLabel);

        trainComboBox.addActionListener(e -> updateSelectedTrain());

        content.add(Box.createVerticalStrut(25));
        content.add(sectionTitle("3. Passenger Details"));
        content.add(Box.createVerticalStrut(12));

        passengerNameField = UiTheme.textField(20);
        passengerAgeField = UiTheme.textField(20);

        content.add(createInputRow("Passenger Name", passengerNameField));
        content.add(Box.createVerticalStrut(12));
        content.add(createInputRow("Passenger Age", passengerAgeField));
        content.add(Box.createVerticalStrut(20));

        JButton bookButton = UiTheme.primaryButton("Confirm Booking");
        bookButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookButton.addActionListener(e -> bookTicket());

        content.add(bookButton);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UiTheme.BACKGROUND);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(UiTheme.PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel createInputRow(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(UiTheme.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel label = UiTheme.label(labelText);
        label.setPreferredSize(new Dimension(190, 35));

        panel.add(label, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private void searchTrains() {

        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();

        if (source.isEmpty() || destination.isEmpty()) {
            showWarning("Please enter both source and destination.");
            return;
        }

        if (source.equalsIgnoreCase(destination)) {
            showWarning("Source and destination cannot be the same.");
            return;
        }

        LocalDate journeyDate;

        try {
            journeyDate = LocalDate.parse(journeyDateField.getText().trim());
        } catch (DateTimeParseException e) {
            showWarning("Enter the journey date in YYYY-MM-DD format.");
            return;
        }

        if (journeyDate.isBefore(LocalDate.now())) {
            showWarning("Journey date cannot be in the past.");
            return;
        }

        try {
            List<TrainSearchResult> results =
                    trainSearchService.searchTrains(
                            source,
                            destination,
                            journeyDate
                    );

            trainComboBox.removeAllItems();
            classComboBox.removeAllItems();

            if (results == null || results.isEmpty()) {
                trainInformationLabel.setText("No trains found for this route and date.");
                availabilityLabel.setText("No availability information.");
                return;
            }

            for (TrainSearchResult result : results) {
                trainComboBox.addItem(result);
            }

            updateSelectedTrain();

            JOptionPane.showMessageDialog(
                    this,
                    results.size() + " train(s) found.",
                    "Search Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {
            showError("Unable to search trains.\n" + e.getMessage());
        }
    }

    private void updateSelectedTrain() {

        TrainSearchResult selected =
                (TrainSearchResult) trainComboBox.getSelectedItem();

        classComboBox.removeAllItems();

        if (selected == null) {
            trainInformationLabel.setText("Search and select a train.");
            availabilityLabel.setText("Available seats will appear here.");
            return;
        }

        Train train = selected.getTrain();

        trainInformationLabel.setText(
                train.getTrainName()
                        + " | Departure: " + train.getDepartureTime()
                        + " | Arrival: " + train.getArrivalTime()
        );

        List<TrainClassInventory> inventories = selected.getInventories();

        if (inventories != null) {
            for (TrainClassInventory inventory : inventories) {
                if (inventory.getAvailableSeats() > 0) {
                    classComboBox.addItem(inventory);
                }
            }
        }

        if (classComboBox.getItemCount() == 0) {
            availabilityLabel.setText("No seats currently available.");
        } else {
            availabilityLabel.setText(
                    classComboBox.getItemCount() + " class option(s) available."
            );
        }
    }


    private void bookTicket() {

        TrainSearchResult selectedTrain =
                (TrainSearchResult) trainComboBox.getSelectedItem();

        TrainClassInventory selectedInventory =
                (TrainClassInventory) classComboBox.getSelectedItem();

        String passengerName = passengerNameField.getText().trim();
        String ageText = passengerAgeField.getText().trim();

        if (selectedTrain == null || selectedInventory == null) {
            showWarning("Please search and select a train and travel class.");
            return;
        }

        if (passengerName.isEmpty() || ageText.isEmpty()) {
            showWarning("Please enter passenger name and age.");
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            showWarning("Passenger age must be a valid number.");
            return;
        }

        if (age < 1 || age > 120) {
            showWarning("Passenger age must be between 1 and 120.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Confirm booking for " + passengerName + "?\n"
                        + "Train: " + selectedTrain.getTrain().getTrainName()
                        + "\nClass: " + selectedInventory.getTravelClass(),
                "Confirm Reservation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            String pnr = reservationService.bookTicket(
                    user.getId(),
                    selectedInventory.getId(),
                    passengerName,
                    age
            );

            if (pnr != null && !pnr.isBlank()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Ticket booked successfully!\n\n"
                                + "PNR: " + pnr
                                + "\nPassenger: " + passengerName
                                + "\nStatus: CONFIRMED",
                        "Booking Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                searchTrains();
                passengerNameField.setText("");
                passengerAgeField.setText("");

            } else {
                showError("Booking could not be completed. Please try again.");
            }

        } catch (Exception e) {
            showError("Ticket booking failed.\n" + e.getMessage());
        }
    }


    private void showWarning(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Validation",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Application Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
