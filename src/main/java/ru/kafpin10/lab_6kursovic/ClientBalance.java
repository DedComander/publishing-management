package ru.kafpin10.lab_6kursovic;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClientBalance {
    private Long clientId;
    private BigDecimal balance;
    private LocalDateTime updatedAt;

    public ClientBalance() {}

    public ClientBalance(Long clientId, BigDecimal balance, LocalDateTime updatedAt) {
        this.clientId = clientId;
        this.balance = balance;
        this.updatedAt = updatedAt;
    }

    // Геттеры и сеттеры
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}