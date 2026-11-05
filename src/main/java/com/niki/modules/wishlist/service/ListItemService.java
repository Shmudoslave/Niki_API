package com.niki.modules.wishlist.service;

import com.niki.modules.wishlist.model.ListItem;
import java.util.List;
import java.util.Optional;
public interface ListItemService {
    List<ListItem> getAllItems();
    Optional<ListItem> getItemById(Long id);
    ListItem createItem(String description, String deviceToken);
    Optional<ListItem> updateItem(Long id, String newDescription, String deviceToken);
    boolean deleteItem(Long id, String deviceToken);
}

