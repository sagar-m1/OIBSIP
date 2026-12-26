
package com.oasis.reservation.model;

import java.time.LocalDateTime;

public class Reservation {

    private Long id;
    private String pnr;
    private Long userId;
    private Long inventoryId;
    private String passengerName;
    private int age;
    private String bookingStatus;
    private LocalDateTime bookingTime;

    public Reservation() {
    }

    public Reservation(Long id, String pnr, Long userId,
                       Long inventoryId, String passengerName,
                       int age, String bookingStatus,
                       LocalDateTime bookingTime) {
        this.id = id;
        this.pnr = pnr;
        this.userId = userId;
        this.inventoryId = inventoryId;
        this.passengerName = passengerName;
        this.age = age;
        this.bookingStatus = bookingStatus;
        this.bookingTime = bookingTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(Long inventoryId) {
        this.inventoryId = inventoryId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }
}
