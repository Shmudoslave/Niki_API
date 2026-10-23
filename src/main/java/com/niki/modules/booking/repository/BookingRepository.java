package com.niki.modules.booking.repository;

import com.niki.modules.booking.model.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<BookingItem, Long> {

    Optional<BookingItem> findByName(Long id);

    List<BookingItem> findAllByOrderByIdAsc();
}