
package com.oasis.reservation.dao;

import com.oasis.reservation.config.DatabaseConnection;
import com.oasis.reservation.model.Train;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainDAO {

    // Save a train.
    public boolean save(Train train) throws SQLException {

        String sql = """
                INSERT INTO trains
                (train_number, train_name, source, destination,
                 departure_time, arrival_time)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, train.getTrainNumber());
            ps.setString(2, train.getTrainName());
            ps.setString(3, train.getSource());
            ps.setString(4, train.getDestination());
            ps.setTime(5, Time.valueOf(train.getDepartureTime()));
            ps.setTime(6, Time.valueOf(train.getArrivalTime()));

            return ps.executeUpdate() == 1;
        }
    }

    // Retrieve all trains.
    public List<Train> findAll() throws SQLException {

        List<Train> trains = new ArrayList<>();

        String sql = "SELECT * FROM trains ORDER BY train_number";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                trains.add(mapTrain(rs));
            }
        }

        return trains;
    }

    // Find a train by its database ID.
    public Train findById(Long id) throws SQLException {

        String sql = "SELECT * FROM trains WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTrain(rs);
                }
            }
        }

        return null;
    }

    // Search trains by source and destination.
    public List<Train> searchByRoute(
            String source, String destination) throws SQLException {

        List<Train> trains = new ArrayList<>();

        String sql = """
                SELECT *
                FROM trains
                WHERE LOWER(TRIM(source)) = LOWER(TRIM(?))
                AND LOWER(TRIM(destination)) = LOWER(TRIM(?))
                ORDER BY departure_time
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, source);
            ps.setString(2, destination);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    trains.add(mapTrain(rs));
                }
            }
        }

        return trains;
    }

    // Convert database record into Train object.
    private Train mapTrain(ResultSet rs) throws SQLException {

        return new Train(
                rs.getLong("id"),
                rs.getString("train_number"),
                rs.getString("train_name"),
                rs.getString("source"),
                rs.getString("destination"),
                rs.getTime("departure_time").toLocalTime(),
                rs.getTime("arrival_time").toLocalTime()
        );
    }
}
