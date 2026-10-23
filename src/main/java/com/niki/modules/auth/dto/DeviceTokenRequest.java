package com.niki.modules.auth.dto;

import lombok.Data;

@Data
public class DeviceTokenRequest {
    private String token;
    private String deviceName;

    public DeviceTokenRequest() {}

    public DeviceTokenRequest(String token, String deviceName) {
        this.token = token;
        this.deviceName = deviceName;
    }
}