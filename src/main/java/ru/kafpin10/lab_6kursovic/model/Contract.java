package ru.kafpin10.lab_6kursovic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Contract {
    private Long contractId;
    private Long orderId;
    private String contractNumber;
    private LocalDate contractDate;
    private BigDecimal totalAmount;
    private BigDecimal advanceAmount;
    private LocalDate signedDate;
    private LocalDate expiryDate;
    private String contractStatus;
    private String filePath;
    private String notes;
    private LocalDateTime createdAt;
    private String createdBy;


    public Contract(Long contractId, Long orderId, String contractNumber, LocalDate contractDate,
                    BigDecimal totalAmount, BigDecimal advanceAmount, LocalDate signedDate,
                    LocalDate expiryDate, String contractStatus, String filePath, String notes,
                    LocalDateTime createdAt, String createdBy) {
        this.contractId = contractId;
        this.orderId = orderId;
        this.contractNumber = contractNumber;
        this.contractDate = contractDate;
        this.totalAmount = totalAmount;
        this.advanceAmount = advanceAmount;
        this.signedDate = signedDate;
        this.expiryDate = expiryDate;
        this.contractStatus = contractStatus;
        this.filePath = filePath;
        this.notes = notes;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }


    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getContractNumber() { return contractNumber; }
    public void setContractNumber(String contractNumber) { this.contractNumber = contractNumber; }
    public LocalDate getContractDate() { return contractDate; }
    public void setContractDate(LocalDate contractDate) { this.contractDate = contractDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getAdvanceAmount() { return advanceAmount; }
    public void setAdvanceAmount(BigDecimal advanceAmount) { this.advanceAmount = advanceAmount; }
    public LocalDate getSignedDate() { return signedDate; }
    public void setSignedDate(LocalDate signedDate) { this.signedDate = signedDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getContractStatus() { return contractStatus; }
    public void setContractStatus(String contractStatus) { this.contractStatus = contractStatus; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}