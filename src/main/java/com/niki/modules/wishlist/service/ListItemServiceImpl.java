package com.niki.modules.wishlist.service;

import com.niki.modules.auth.repository.DeviceTokenRepository;
import com.niki.modules.auth.service.PushNotificationService;
import com.niki.modules.wishlist.model.ListItem;
import com.niki.modules.wishlist.repository.ListItemRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ListItemServiceImpl implements ListItemService {

    private final ListItemRepository repository;
    private final PushNotificationService pushService;
    private final DeviceTokenRepository deviceTokenRepository;

    public ListItemServiceImpl(ListItemRepository repository,
                               PushNotificationService pushService,
                               DeviceTokenRepository deviceTokenRepository) {
        this.repository = repository;
        this.pushService = pushService;
        this.deviceTokenRepository = deviceTokenRepository;
    }

    @Override
    public List<ListItem> getAllItems() {
        return repository.findAllByOrderByCreatedAtAsc();
    }

    @Override
    public Optional<ListItem> getItemById(Long id) {
        return repository.findById(id);
    }

    @Override
    public ListItem createItem(String description, String deviceToken) {
        ListItem item = new ListItem();
        item.setDescription(description);
        item.setCreatedAt(LocalDateTime.now());
        ListItem saved = repository.save(item);

        sendPushNotificationToAllDevices(deviceToken, "Новое желание! 🎯", description);
        return saved;
    }

    @Override
    public Optional<ListItem> updateItem(Long id, String newDescription, String deviceToken) {
        return repository.findById(id).map(item -> {
            String oldDescription = item.getDescription();
            item.setDescription(newDescription);
            ListItem updated = repository.save(item);

            sendPushNotificationToAllDevices(deviceToken, "Желание обновлено ✏️",
                    "Было: " + oldDescription + " → Стало: " + newDescription);
            return updated;
        });
    }

    @Override
    public boolean deleteItem(Long id, String deviceToken) {
        Optional<ListItem> itemOpt = repository.findById(id);
        if (itemOpt.isPresent()) {
            ListItem item = itemOpt.get();
            repository.deleteById(id);
            sendPushNotificationToAllDevices(deviceToken, "Желание удалено 🗑️", item.getDescription());
            return true;
        }
        return false;
    }

    @Async
    protected void sendPushNotificationToAllDevices(String authorDeviceToken, String title, String body) {
        try {
            var deviceTokens = deviceTokenRepository.findAll();
            for (var dt : deviceTokens) {
                // Пропускаем устройство, с которого было совершено действие
                if (authorDeviceToken != null && authorDeviceToken.equals(dt.getToken())) {
                    continue;
                }
                try {
                    pushService.sendNotification(dt.getToken(), title, body);
                } catch (Exception e) {
                    System.err.println("❌ Ошибка отправки на " + dt.getDeviceName() + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Ошибка массовой отправки: " + e.getMessage());
        }
    }
}