package ru.kafpin10.lab_6kursovic;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AuthorBalance {
    private Long authorId;
    private BigDecimal balance;
    private LocalDateTime updatedAt;

    public AuthorBalance() {}

    public AuthorBalance(Long authorId, BigDecimal balance, LocalDateTime updatedAt) {
        this.authorId = authorId;
        this.balance = balance;
        this.updatedAt = updatedAt;
    }

    // Геттеры и сеттеры
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}