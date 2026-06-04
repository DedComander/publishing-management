package ru.kafpin10.lab_6kursovic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Payment {
    private Long paymentId;
    private Long orderId;
    private Long contractId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentType;
    private String paymentStatus;
    private String transactionRef;
    private String notes;
    private LocalDateTime createdAt;
    private String createdBy;

    public Payment(Long paymentId, Long orderId, Long contractId, BigDecimal amount,
                   LocalDate paymentDate, String paymentType, String paymentStatus,
                   String transactionRef, String notes, LocalDateTime createdAt, String createdBy) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.contractId = contractId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentType = paymentType;
        this.paymentStatus = paymentStatus;
        this.transactionRef = transactionRef;
        this.notes = notes;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }


    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}