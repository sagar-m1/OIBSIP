
package com.oasis.reservation.service;

import com.oasis.reservation.config.DatabaseConnection;
import com.oasis.reservation.dao.ReservationDAO;
import com.oasis.reservation.dao.TrainClassInventoryDAO;
import com.oasis.reservation.dao.TrainScheduleDAO;
import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.model.ReservationDetails;
import com.oasis.reservation.model.TrainClassInventory;
import com.oasis.reservation.model.TrainSchedule;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ReservationService {

    private final ReservationDAO reservationDAO;
    private final TrainClassInventoryDAO inventoryDAO;
    private final TrainScheduleDAO scheduleDAO;

    public ReservationService() {
        reservationDAO = new ReservationDAO();
        inventoryDAO = new TrainClassInventoryDAO();
        scheduleDAO = new TrainScheduleDAO();
    }

    public String bookTicket(
            Long userId,
            Long inventoryId,
            String passengerName,
            int age
    ) throws Exception {

        if (userId == null || inventoryId == null) {
            throw new IllegalArgumentException("Invalid booking request.");
        }

        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name is required.");
        }

        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("Invalid passenger age.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                TrainClassInventory inventory =
                        inventoryDAO.findByIdForUpdate(
                                connection, inventoryId
                        );

                if (inventory == null) {
                    throw new IllegalArgumentException(
                            "Seat inventory not found."
                    );
                }

                TrainSchedule schedule =
                        scheduleDAO.findById(
                                connection, inventory.getScheduleId()
                        );

                if (schedule == null
                        || !"ACTIVE".equals(schedule.getScheduleStatus())) {
                    throw new IllegalStateException(
                            "Train schedule is unavailable."
                    );
                }

                if (schedule.getJourneyDate().isBefore(LocalDate.now())) {
                    throw new IllegalStateException(
                            "Cannot book a past journey."
                    );
                }

                if (!inventoryDAO.reserveSeat(connection, inventoryId)) {
                    throw new IllegalStateException(
                            "No seats available. Please try again."
                    );
                }

                String pnr = generatePNR();

                Reservation reservation = new Reservation();
                reservation.setPnr(pnr);
                reservation.setUserId(userId);
                reservation.setInventoryId(inventoryId);
                reservation.setPassengerName(passengerName.trim());
                reservation.setAge(age);
                reservation.setBookingStatus("CONFIRMED");

                if (!reservationDAO.save(connection, reservation)) {
                    throw new IllegalStateException(
                            "Could not save reservation."
                    );
                }

                connection.commit();
                return pnr;

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public boolean cancelTicket(String pnr, Long userId)
            throws Exception {

        if (pnr == null || pnr.trim().isEmpty() || userId == null) {
            throw new IllegalArgumentException(
                    "Invalid cancellation request."
            );
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Reservation reservation =
                        reservationDAO.findByPnrForUpdate(
                                connection, pnr.trim()
                        );

                if (reservation == null) {
                    throw new IllegalArgumentException(
                            "Reservation not found."
                    );
                }

                if (!reservation.getUserId().equals(userId)) {
                    throw new IllegalArgumentException(
                            "You cannot cancel another user's reservation."
                    );
                }

                if (!"CONFIRMED".equals(reservation.getBookingStatus())) {
                    throw new IllegalStateException(
                            "Reservation is already cancelled."
                    );
                }

                TrainClassInventory inventory =
                        inventoryDAO.findByIdForUpdate(
                                connection, reservation.getInventoryId()
                        );

                if (inventory == null) {
                    throw new IllegalStateException(
                            "Seat inventory not found."
                    );
                }

                if (!reservationDAO.updateStatus(
                        connection, pnr.trim(), "CANCELLED")) {
                    throw new IllegalStateException(
                            "Could not update reservation status."
                    );
                }

                if (!inventoryDAO.releaseSeat(
                        connection, reservation.getInventoryId())) {
                    throw new IllegalStateException(
                            "Could not restore the seat."
                    );
                }

                connection.commit();
                return true;

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Reservation getReservationByPnr(String pnr)
            throws Exception {

        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a PNR.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            return reservationDAO.findByPnrWithConnection(
                    connection, pnr.trim()
            );
        }
    }

    // Retrieve complete ticket information.
    public ReservationDetails getTicketDetails(String pnr)
            throws Exception {

        if (pnr == null || pnr.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a PNR.");
        }

        return reservationDAO.findDetailsByPnr(pnr.trim());
    }

    public List<Reservation> getMyReservations(Long userId)
            throws Exception {

        if (userId == null) {
            throw new IllegalArgumentException("Invalid user.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            return reservationDAO.findByUserIdWithConnection(
                    connection, userId
            );
        }
    }

    private String generatePNR() {

        return "PNR" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase();
    }
}
