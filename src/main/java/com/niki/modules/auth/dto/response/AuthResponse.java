package com.niki.modules.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthResponse {

    @JsonProperty("accessToken")
    private String accessToken;

    @JsonProperty("expiresIn")
    private long expiresIn;

    @JsonProperty("user")
    private UserInfo user;

    public AuthResponse() {}

    public AuthResponse(String accessToken, long expiresIn, UserInfo user) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public static class UserInfo {
        private Long id;
        private String name;
        private String username;
        private String avatar;
        private String bio;
        private String city;
        private boolean isOnline;

        public UserInfo() {}

        public UserInfo(Long id, String name, String username, String avatar, String bio, String city, boolean isOnline) {
            this.id = id;
            this.name = name;
            this.username = username;
            this.avatar = avatar;
            this.bio = bio;
            this.city = city;
            this.isOnline = isOnline;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public boolean getIsOnline() { return isOnline; }
        public void setIsOnline(boolean isOnline) { this.isOnline = isOnline; }
    }
}