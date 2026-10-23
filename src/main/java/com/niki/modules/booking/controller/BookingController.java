package com.niki.modules.booking.controller;

import com.niki.modules.booking.dto.BookingRequest;
import com.niki.modules.booking.model.BookingItem;
import com.niki.modules.booking.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<BookingItem>> getAll() {
        return ResponseEntity.ok(service.getAllItems());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> book(@PathVariable Long id) {
        try {
            BookingItem booked = service.bookItem(id);
            return ResponseEntity.ok(booked);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}