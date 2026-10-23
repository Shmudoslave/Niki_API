package com.niki.modules.wishlist.service;

import com.niki.modules.auth.model.DeviceToken;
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

    // Конструктор с внедрением всех зависимостей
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
    public ListItem createItem(String description) {
        ListItem item = new ListItem();
        item.setDescription(description);
        item.setCreatedAt(LocalDateTime.now());

        ListItem saved = repository.save(item);

        // 🔔 Асинхронная отправка уведомления
        sendPushNotificationToAllDevices(
                "Новое желание! 🎯",
                description
        );

        return saved;
    }

    @Override
    public Optional<ListItem> updateItem(Long id, String newDescription) {
        return repository.findById(id).map(item -> {
            String oldDescription = item.getDescription();
            item.setDescription(newDescription);
            ListItem updated = repository.save(item);

            // 🔔 Асинхронная отправка уведомления об обновлении
            sendPushNotificationToAllDevices(
                    "Желание обновлено ✏️",
                    "Было: " + oldDescription + " → Стало: " + newDescription
            );

            return updated;
        });
    }

    @Override
    public boolean deleteItem(Long id) {
        Optional<ListItem> itemOpt = repository.findById(id);
        if (itemOpt.isPresent()) {
            ListItem item = itemOpt.get();
            repository.deleteById(id);

            // 🔔 Асинхронная отправка уведомления об удалении
            sendPushNotificationToAllDevices(
                    "Желание удалено 🗑️",
                    item.getDescription()
            );

            return true;
        }
        return false;
    }

    // =============================================
    // Приватные методы для работы с уведомлениями
    // =============================================

    /**
     * Отправляет push-уведомление на все зарегистрированные устройства.
     * Выполняется асинхронно, чтобы не блокировать основной поток.
     */
    @Async
    protected void sendPushNotificationToAllDevices(String title, String body) {
        List<DeviceToken> deviceTokens = deviceTokenRepository.findAll();

        if (deviceTokens.isEmpty()) {
            System.out.println("📭 Нет зарегистрированных устройств");
            return;
        }

        for (DeviceToken deviceToken : deviceTokens) {
            try {
                pushService.sendNotification(deviceToken.getToken(), title, body);
                System.out.println("✅ Уведомление отправлено на: " + deviceToken.getDeviceName());
            } catch (Exception e) {
                System.err.println("❌ Ошибка отправки: " + e.getMessage());
            }
        }
    }

}