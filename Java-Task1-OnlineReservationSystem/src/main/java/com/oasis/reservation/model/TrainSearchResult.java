
package com.oasis.reservation.model;

import java.util.List;

public class TrainSearchResult {

    private Train train;
    private TrainSchedule schedule;
    private List<TrainClassInventory> inventories;

    public TrainSearchResult(
            Train train,
            TrainSchedule schedule,
            List<TrainClassInventory> inventories) {

        this.train = train;
        this.schedule = schedule;
        this.inventories = inventories;
    }

    public Train getTrain() {
        return train;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public TrainSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(TrainSchedule schedule) {
        this.schedule = schedule;
    }

    public List<TrainClassInventory> getInventories() {
        return inventories;
    }

    public void setInventories(
            List<TrainClassInventory> inventories) {
        this.inventories = inventories;
    }
}
