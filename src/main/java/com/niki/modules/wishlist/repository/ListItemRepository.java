package com.niki.modules.wishlist.repository;

import com.niki.modules.wishlist.model.ListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ListItemRepository extends JpaRepository<ListItem, Long>
{
    List<ListItem> findAllByOrderByCreatedAtAsc();
}

