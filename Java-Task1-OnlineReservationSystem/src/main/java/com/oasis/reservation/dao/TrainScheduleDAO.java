
package com.oasis.reservation.dao;

import com.oasis.reservation.config.DatabaseConnection;
import com.oasis.reservation.model.TrainSchedule;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TrainScheduleDAO {

    // Save a train schedule.
    public boolean save(TrainSchedule schedule) throws SQLException {

        String sql = """
                INSERT INTO train_schedules
                (train_id, journey_date, schedule_status)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, schedule.getTrainId());
            ps.setDate(2, Date.valueOf(schedule.getJourneyDate()));
            ps.setString(3, schedule.getScheduleStatus());

            return ps.executeUpdate() == 1;
        }
    }

    // Find schedule by ID using a new connection.
    public TrainSchedule findById(Long scheduleId) throws SQLException {

        try (Connection con = DatabaseConnection.getConnection()) {
            return findById(con, scheduleId);
        }
    }

    // Find schedule using an existing connection.
    public TrainSchedule findById(
            Connection con, Long scheduleId) throws SQLException {

        String sql = """
                SELECT *
                FROM train_schedules
                WHERE id = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, scheduleId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSchedule(rs);
                }
            }
        }

        return null;
    }

    // Find active schedules for a train on a particular date.
    public List<TrainSchedule> findByTrainAndDate(
            Long trainId, LocalDate journeyDate) throws SQLException {

        List<TrainSchedule> schedules = new ArrayList<>();

        String sql = """
                SELECT *
                FROM train_schedules
                WHERE train_id = ?
                AND journey_date = ?
                AND schedule_status = 'ACTIVE'
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, trainId);
            ps.setDate(2, Date.valueOf(journeyDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapSchedule(rs));
                }
            }
        }

        return schedules;
    }

    // Convert database result into Java object.
    private TrainSchedule mapSchedule(ResultSet rs)
            throws SQLException {

        return new TrainSchedule(
                rs.getLong("id"),
                rs.getLong("train_id"),
                rs.getDate("journey_date").toLocalDate(),
                rs.getString("schedule_status")
        );
    }
}
