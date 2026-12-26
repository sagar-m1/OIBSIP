
package com.oasis.reservation.service;

import com.oasis.reservation.dao.TrainDAO;
import com.oasis.reservation.dao.TrainScheduleDAO;
import com.oasis.reservation.dao.TrainClassInventoryDAO;
import com.oasis.reservation.model.Train;
import com.oasis.reservation.model.TrainSchedule;
import com.oasis.reservation.model.TrainClassInventory;
import com.oasis.reservation.model.TrainSearchResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TrainSearchService {

    private final TrainDAO trainDAO;
    private final TrainScheduleDAO scheduleDAO;
    private final TrainClassInventoryDAO inventoryDAO;

    public TrainSearchService() {
        trainDAO = new TrainDAO();
        scheduleDAO = new TrainScheduleDAO();
        inventoryDAO = new TrainClassInventoryDAO();
    }

    public List<TrainSearchResult> searchTrains(
            String source,
            String destination,
            LocalDate journeyDate) throws Exception {

        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter source station.");
        }

        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter destination station.");
        }

        if (source.trim().equalsIgnoreCase(destination.trim())) {
            throw new IllegalArgumentException(
                    "Source and destination cannot be the same."
            );
        }

        if (journeyDate == null
                || journeyDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Select a valid journey date."
            );
        }

        List<Train> trains = trainDAO.searchByRoute(
                source.trim(),
                destination.trim()
        );

        List<TrainSearchResult> results = new ArrayList<>();

        for (Train train : trains) {

            List<TrainSchedule> schedules =
                    scheduleDAO.findByTrainAndDate(
                            train.getId(), journeyDate
                    );

            for (TrainSchedule schedule : schedules) {

                List<TrainClassInventory> inventories =
                        inventoryDAO.findByScheduleId(schedule.getId());

                results.add(new TrainSearchResult(
                        train,
                        schedule,
                        inventories
                ));
            }
        }

        return results;
    }
}
