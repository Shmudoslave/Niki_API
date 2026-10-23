package com.niki.modules.auth.controller;

import com.niki.modules.auth.dto.DeviceTokenRequest;
import com.niki.modules.auth.model.DeviceToken;
import com.niki.modules.auth.repository.DeviceTokenRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/device-tokens")
public class DeviceTokenController {

    private final DeviceTokenRepository tokenRepository;

    public DeviceTokenController(DeviceTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> registerToken(@RequestBody DeviceTokenRequest request) {
        tokenRepository.findByToken(request.getToken())
                .ifPresent(tokenRepository::delete);

        DeviceToken newToken = new DeviceToken();
        newToken.setToken(request.getToken());
        newToken.setDeviceName(request.getDeviceName());
        newToken.setCreatedAt(java.time.LocalDateTime.now());

        tokenRepository.save(newToken);

        System.out.println("✅ Токен сохранён: " + request.getToken());

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/logout")
    public ResponseEntity<Void> logout(@RequestParam String token) {
        tokenRepository.findByToken(token)
                .ifPresent(tokenRepository::delete);
        return ResponseEntity.noContent().build();
    }
}