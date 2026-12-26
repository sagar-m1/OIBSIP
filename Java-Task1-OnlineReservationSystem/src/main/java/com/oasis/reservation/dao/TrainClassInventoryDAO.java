
package com.oasis.reservation.dao;

import com.oasis.reservation.config.DatabaseConnection;
import com.oasis.reservation.model.TrainClassInventory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainClassInventoryDAO {

    public boolean save(TrainClassInventory inventory)
            throws SQLException {

        String sql = """
                INSERT INTO train_class_inventory
                (schedule_id, travel_class, total_seats, available_seats)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, inventory.getScheduleId());
            ps.setString(2, inventory.getTravelClass());
            ps.setInt(3, inventory.getTotalSeats());
            ps.setInt(4, inventory.getAvailableSeats());

            return ps.executeUpdate() == 1;
        }
    }

    // Find inventory for a schedule.
    public List<TrainClassInventory> findByScheduleId(
            Long scheduleId) throws SQLException {

        try (Connection con = DatabaseConnection.getConnection()) {
            return findByScheduleId(con, scheduleId);
        }
    }

    // Find inventory using an existing connection.
    public List<TrainClassInventory> findByScheduleId(
            Connection con, Long scheduleId) throws SQLException {

        List<TrainClassInventory> inventories = new ArrayList<>();

        String sql = """
                SELECT *
                FROM train_class_inventory
                WHERE schedule_id = ?
                ORDER BY travel_class
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, scheduleId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inventories.add(mapInventory(rs));
                }
            }
        }

        return inventories;
    }

    // Lock inventory during booking or cancellation.
    public TrainClassInventory findByIdForUpdate(
            Connection con, Long inventoryId) throws SQLException {

        String sql = """
                SELECT *
                FROM train_class_inventory
                WHERE id = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, inventoryId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapInventory(rs);
                }
            }
        }

        return null;
    }

    // Reduce available seats.
    public boolean reserveSeat(
            Connection con, Long inventoryId) throws SQLException {

        String sql = """
                UPDATE train_class_inventory
                SET available_seats = available_seats - 1
                WHERE id = ?
                AND available_seats > 0
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, inventoryId);
            return ps.executeUpdate() == 1;
        }
    }

    // Restore available seats after cancellation.
    public boolean releaseSeat(
            Connection con, Long inventoryId) throws SQLException {

        String sql = """
                UPDATE train_class_inventory
                SET available_seats = available_seats + 1
                WHERE id = ?
                AND available_seats < total_seats
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, inventoryId);
            return ps.executeUpdate() == 1;
        }
    }

    private TrainClassInventory mapInventory(ResultSet rs)
            throws SQLException {

        return new TrainClassInventory(
                rs.getLong("id"),
                rs.getLong("schedule_id"),
                rs.getString("travel_class"),
                rs.getInt("total_seats"),
                rs.getInt("available_seats")
        );
    }
}
