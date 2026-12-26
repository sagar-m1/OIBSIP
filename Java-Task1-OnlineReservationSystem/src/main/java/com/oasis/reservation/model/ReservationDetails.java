
package com.oasis.reservation.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ReservationDetails {

    private Long reservationId;
    private String pnr;
    private String passengerName;
    private int age;
    private String bookingStatus;
    private LocalDateTime bookingTime;

    private String trainNumber;
    private String trainName;
    private String source;
    private String destination;

    private LocalDate journeyDate;
    private LocalTime departureTime;
    private LocalTime arrivalTime;

    private String travelClass;

    public ReservationDetails(
            Long reservationId,
            String pnr,
            String passengerName,
            int age,
            String bookingStatus,
            LocalDateTime bookingTime,
            String trainNumber,
            String trainName,
            String source,
            String destination,
            LocalDate journeyDate,
            LocalTime departureTime,
            LocalTime arrivalTime,
            String travelClass) {

        this.reservationId = reservationId;
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.age = age;
        this.bookingStatus = bookingStatus;
        this.bookingTime = bookingTime;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.journeyDate = journeyDate;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.travelClass = travelClass;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public String getPnr() {
        return pnr;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public int getAge() {
        return age;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public String getTrainName() {
        return trainName;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public String getTravelClass() {
        return travelClass;
    }
}
