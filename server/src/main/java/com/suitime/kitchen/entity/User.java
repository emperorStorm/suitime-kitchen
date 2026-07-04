package com.suitime.kitchen.entity;

public class User {

    private Long id;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private String passwordHash;
    private Long currentKitchenId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Long getCurrentKitchenId() {
        return currentKitchenId;
    }

    public void setCurrentKitchenId(Long currentKitchenId) {
        this.currentKitchenId = currentKitchenId;
    }
}
