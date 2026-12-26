
package com.oasis.reservation.dao;

import com.oasis.reservation.config.DatabaseConnection;
import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.model.ReservationDetails;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    // Save reservation within an existing transaction.
    public boolean save(Connection con, Reservation reservation)
            throws SQLException {

        String sql = """
                INSERT INTO reservations
                (pnr, user_id, inventory_id, passenger_name, age, booking_status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, reservation.getPnr());
            ps.setLong(2, reservation.getUserId());
            ps.setLong(3, reservation.getInventoryId());
            ps.setString(4, reservation.getPassengerName());
            ps.setInt(5, reservation.getAge());
            ps.setString(6, reservation.getBookingStatus());

            return ps.executeUpdate() == 1;
        }
    }

    // Find reservation by PNR.
    public Reservation findByPnr(String pnr) throws SQLException {

        String sql = "SELECT * FROM reservations WHERE pnr = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapReservation(rs);
                }
            }
        }

        return null;
    }

    // Find reservation using an existing connection.
    public Reservation findByPnrWithConnection(
            Connection con, String pnr) throws SQLException {

        String sql = "SELECT * FROM reservations WHERE pnr = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapReservation(rs);
                }
            }
        }

        return null;
    }

    // Lock reservation during cancellation.
    public Reservation findByPnrForUpdate(
            Connection con, String pnr) throws SQLException {

        String sql = """
                SELECT *
                FROM reservations
                WHERE pnr = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapReservation(rs);
                }
            }
        }

        return null;
    }

    // Find all reservations belonging to a user.
    public List<Reservation> findByUserId(Long userId)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT *
                FROM reservations
                WHERE user_id = ?
                ORDER BY booking_time DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapReservation(rs));
                }
            }
        }

        return reservations;
    }

    // Find reservations using an existing connection.
    public List<Reservation> findByUserIdWithConnection(
            Connection con, Long userId) throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT *
                FROM reservations
                WHERE user_id = ?
                ORDER BY booking_time DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapReservation(rs));
                }
            }
        }

        return reservations;
    }

    // Update confirmed reservation status.
    public boolean updateStatus(
            Connection con, String pnr, String status)
            throws SQLException {

        String sql = """
                UPDATE reservations
                SET booking_status = ?
                WHERE pnr = ?
                AND booking_status = 'CONFIRMED'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, pnr);

            return ps.executeUpdate() == 1;
        }
    }

    // Retrieve complete ticket details using PNR.
    public ReservationDetails findDetailsByPnr(String pnr)
            throws SQLException {

        String sql = """
                SELECT
                    r.id AS reservation_id,
                    r.pnr,
                    r.passenger_name,
                    r.age,
                    r.booking_status,
                    r.booking_time,

                    t.train_number,
                    t.train_name,
                    t.source,
                    t.destination,

                    ts.journey_date,
                    t.departure_time,
                    t.arrival_time,

                    i.travel_class

                FROM reservations r

                JOIN train_class_inventory i
                    ON r.inventory_id = i.id

                JOIN train_schedules ts
                    ON i.schedule_id = ts.id

                JOIN trains t
                    ON ts.train_id = t.id

                WHERE r.pnr = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Timestamp bookingTimestamp =
                            rs.getTimestamp("booking_time");

                    return new ReservationDetails(
                            rs.getLong("reservation_id"),
                            rs.getString("pnr"),
                            rs.getString("passenger_name"),
                            rs.getInt("age"),
                            rs.getString("booking_status"),

                            bookingTimestamp != null
                                    ? bookingTimestamp.toLocalDateTime()
                                    : null,

                            rs.getString("train_number"),
                            rs.getString("train_name"),
                            rs.getString("source"),
                            rs.getString("destination"),

                            rs.getDate("journey_date").toLocalDate(),
                            rs.getTime("departure_time").toLocalTime(),
                            rs.getTime("arrival_time").toLocalTime(),

                            rs.getString("travel_class")
                    );
                }
            }
        }

        return null;
    }

    // Convert database record into Reservation object.
    private Reservation mapReservation(ResultSet rs)
            throws SQLException {

        Timestamp timestamp = rs.getTimestamp("booking_time");

        return new Reservation(
                rs.getLong("id"),
                rs.getString("pnr"),
                rs.getLong("user_id"),
                rs.getLong("inventory_id"),
                rs.getString("passenger_name"),
                rs.getInt("age"),
                rs.getString("booking_status"),
                timestamp != null
                        ? timestamp.toLocalDateTime()
                        : null
        );
    }
}
