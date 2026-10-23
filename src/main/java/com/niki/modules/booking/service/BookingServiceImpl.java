package com.niki.modules.booking.service;

import com.niki.modules.booking.model.BookingItem;
import com.niki.modules.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository repository;

    public BookingServiceImpl(BookingRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<BookingItem> getAllItems() {
        return repository.findAllByOrderByIdAsc();
    }

    @Override
    public BookingItem bookItem(Long id) {
        // 1. Находим желание по ID
        BookingItem item = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Желание не найдено, id: " + id));

        // 2. Проверяем, свободно ли оно
        if (item.isBooked()) {
            throw new RuntimeException("Желание уже забронировано");
        }

        // 3. Бронируем
        item.setBooked(true);
        item.setBookedAt(LocalDateTime.now());

        return repository.save(item);
    }
}