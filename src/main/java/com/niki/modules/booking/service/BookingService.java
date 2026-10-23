package com.niki.modules.booking.service;

import com.niki.modules.booking.model.BookingItem;
import java.util.List;

public interface BookingService {
    List<BookingItem> getAllItems();
    BookingItem bookItem(Long id);
}