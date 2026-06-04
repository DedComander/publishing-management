package ru.kafpin10.lab_6kursovic.model;

import java.time.LocalDateTime;

public class User {
    private Long userId;
    private String phone;
    private String passwordHash;
    private String role; // ADMIN, CLIENT, AUTHOR
    private Long relatedId; // clientId или authorId
    private LocalDateTime createdAt;
    private Boolean isActive;


    public User() {}

    public User(Long userId, String phone, String passwordHash, String role, Long relatedId, LocalDateTime createdAt, Boolean isActive) {
        this.userId = userId;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.relatedId = relatedId;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }


    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Long getRelatedId() { return relatedId; }
    public void setRelatedId(Long relatedId) { this.relatedId = relatedId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}