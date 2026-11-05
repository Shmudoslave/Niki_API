package com.niki.modules.wishlist.controller;

import com.niki.modules.wishlist.model.ListItem;
import com.niki.modules.wishlist.service.ListItemService;
import com.niki.modules.wishlist.dto.CreateItemRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/list-items")
public class ListItemController {

    private final ListItemService service;

    public ListItemController(ListItemService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ListItem>> getAll() {
        return ResponseEntity.ok(service.getAllItems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListItem> getById(@PathVariable Long id) {
        return service.getItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ListItem> create(@RequestBody CreateItemRequest request,
                                           @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        ListItem created = service.createItem(request.getDescription(), deviceToken);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListItem> update(@PathVariable Long id,
                                           @RequestBody CreateItemRequest request,
                                           @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return service.updateItem(id, request.getDescription(), deviceToken)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader(value = "X-Device-Token", required = false) String deviceToken) {
        if (service.deleteItem(id, deviceToken)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
