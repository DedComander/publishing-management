package ru.kafpin10.lab_6kursovic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Author {
    private Long authorId;
    private String fullName;
    private LocalDate birthDate;
    private String email;
    private String phone;
    private String biography;
    private LocalDateTime createdAt;
    private String createdBy;
    private Boolean isDeleted;


    public Author(Long authorId, String fullName, LocalDate birthDate,
                  String email, String phone, String biography,
                  LocalDateTime createdAt, String createdBy, Boolean isDeleted) {
        this.authorId = authorId;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.email = email;
        this.phone = phone;
        this.biography = biography;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.isDeleted = isDeleted;
    }


    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBiography() { return biography; }
    public void setBiography(String biography) { this.biography = biography; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    @Override
    public String toString() {
        return fullName;
    }
}