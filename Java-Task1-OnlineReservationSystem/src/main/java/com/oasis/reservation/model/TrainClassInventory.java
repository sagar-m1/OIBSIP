
package com.oasis.reservation.model;

public class TrainClassInventory {

    private Long id;
    private Long scheduleId;
    private String travelClass;
    private int totalSeats;
    private int availableSeats;

    public TrainClassInventory() {
    }

    public TrainClassInventory(Long id, Long scheduleId,
                               String travelClass,
                               int totalSeats, int availableSeats) {
        this.id = id;
        this.scheduleId = scheduleId;
        this.travelClass = travelClass;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public String getTravelClass() {
        return travelClass;
    }

    public void setTravelClass(String travelClass) {
        this.travelClass = travelClass;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }
}
