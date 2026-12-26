
package com.oasis.reservation.model;

import java.time.LocalDate;

public class TrainSchedule {

    private Long id;
    private Long trainId;
    private LocalDate journeyDate;
    private String scheduleStatus;

    public TrainSchedule() {
    }

    public TrainSchedule(Long id, Long trainId,
                         LocalDate journeyDate,
                         String scheduleStatus) {

        this.id = id;
        this.trainId = trainId;
        this.journeyDate = journeyDate;
        this.scheduleStatus = scheduleStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTrainId() {
        return trainId;
    }

    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public String getScheduleStatus() {
        return scheduleStatus;
    }

    public void setScheduleStatus(String scheduleStatus) {
        this.scheduleStatus = scheduleStatus;
    }
}
