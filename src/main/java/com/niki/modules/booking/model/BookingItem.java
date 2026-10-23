package com.niki.modules.booking.model;

import jakarta.persistence.*;
import lombok.Generated;
import org.checkerframework.checker.units.qual.C;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking_items")
public class BookingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Column(nullable = false)
    private boolean booked = false;

    @Column (name = "booked_at")
    private LocalDateTime bookedAt;

    public BookingItem() {}

    public BookingItem(String name) {
        this.name = name;
        this.booked = false;
        this.bookedAt = null;
    }

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public boolean isBooked()
    {
        return booked;
    }

    public void setBooked(boolean booked)
    {
        this.booked = booked;
    }

    public LocalDateTime getBookedAt()
    {
        return bookedAt;
    }

    public void setBookedAt(LocalDateTime bookedAt)
    {
        this.bookedAt = bookedAt;
    }
}
