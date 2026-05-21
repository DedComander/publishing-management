package ru.kafpin10.lab_6kursovic;

import java.math.BigDecimal;

public class OrderAuthor {
    private Long orderAuthorId;
    private Long orderId;
    private Long authorId;
    private String authorRole;
    private BigDecimal royaltyPercent;

    public OrderAuthor(Long orderAuthorId, Long orderId, Long authorId, String authorRole, BigDecimal royaltyPercent) {
        this.orderAuthorId = orderAuthorId;
        this.orderId = orderId;
        this.authorId = authorId;
        this.authorRole = authorRole;
        this.royaltyPercent = royaltyPercent;
    }

    public Long getOrderAuthorId() { return orderAuthorId; }
    public void setOrderAuthorId(Long orderAuthorId) { this.orderAuthorId = orderAuthorId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }
    public BigDecimal getRoyaltyPercent() { return royaltyPercent; }
    public void setRoyaltyPercent(BigDecimal royaltyPercent) { this.royaltyPercent = royaltyPercent; }
}