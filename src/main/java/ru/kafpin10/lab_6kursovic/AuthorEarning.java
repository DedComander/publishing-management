package ru.kafpin10.lab_6kursovic;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AuthorEarning {
    private Long earningId;
    private Long orderId;
    private Long authorId;
    private BigDecimal amount;
    private String status; // PENDING, PAID
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    // Конструктор
    public AuthorEarning(Long earningId, Long orderId, Long authorId, BigDecimal amount,
                         String status, LocalDateTime createdAt, LocalDateTime paidAt) {
        this.earningId = earningId;
        this.orderId = orderId;
        this.authorId = authorId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.paidAt = paidAt;
    }

    // Геттеры и сеттеры
    public Long getEarningId() { return earningId; }
    public void setEarningId(Long earningId) { this.earningId = earningId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
}