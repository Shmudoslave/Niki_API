package com.niki.modules.booking.dto;

public class BookingRequest {

    private Long id;  // ← вместо name

    public BookingRequest() {}

    public BookingRequest(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}