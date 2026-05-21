package ru.kafpin10.lab_6kursovic;

import javafx.scene.input.DataFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Order {
    private Long orderId;
    private String orderNumber;
    private Long clientId;
    private String clientName;  // Из JOIN с clients
    private Long productTypeId;
    private String productTypeName;  // Из JOIN с product_types
    private Long paperTypeId;
    private String paperName;  // Из JOIN с paper_types
    private String format;
    private Integer pageCount;
    private Integer circulation;
    private String colorType;
    private LocalDate orderDate;
    private LocalDate deadlineDate;
    private LocalDate completionDate;
    private String orderStatus;
    private BigDecimal unitPriceSnap;
    private BigDecimal paperPriceSnap;
    private BigDecimal totalCost;
    private String notes;
    private LocalDateTime createdAt;
    private String createdBy;
    private String title;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public Long getProductTypeId() {
        return productTypeId;
    }

    public void setProductTypeId(Long productTypeId) {
        this.productTypeId = productTypeId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getProductTypeName() {
        return productTypeName;
    }

    public void setProductTypeName(String productTypeName) {
        this.productTypeName = productTypeName;
    }

    public Long getPaperTypeId() {
        return paperTypeId;
    }

    public void setPaperTypeId(Long paperTypeId) {
        this.paperTypeId = paperTypeId;
    }

    public String getPaperName() {
        return paperName;
    }

    public void setPaperName(String paperName) {
        this.paperName = paperName;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public Integer getCirculation() {
        return circulation;
    }

    public void setCirculation(Integer circulation) {
        this.circulation = circulation;
    }

    public String getColorType() {
        return colorType;
    }

    public void setColorType(String colorType) {
        this.colorType = colorType;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDate getDeadlineDate() {
        return deadlineDate;
    }

    public void setDeadlineDate(LocalDate deadlineDate) {
        this.deadlineDate = deadlineDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public BigDecimal getUnitPriceSnap() {
        return unitPriceSnap;
    }

    public void setUnitPriceSnap(BigDecimal unitPriceSnap) {
        this.unitPriceSnap = unitPriceSnap;
    }

    public BigDecimal getPaperPriceSnap() {
        return paperPriceSnap;
    }

    public void setPaperPriceSnap(BigDecimal paperPriceSnap) {
        this.paperPriceSnap = paperPriceSnap;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Order(Long orderId, String orderNumber, Long clientId, String clientName,
                 Long productTypeId, String productTypeName, Long paperTypeId,
                 String paperName, String format, Integer pageCount, Integer circulation,
                 String colorType, LocalDate orderDate, LocalDate deadlineDate,
                 LocalDate completionDate, String orderStatus, BigDecimal unitPriceSnap,
                 BigDecimal paperPriceSnap, BigDecimal totalCost, String notes,
                 LocalDateTime createdAt, String createdBy, String title) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.clientId = clientId;
        this.clientName = clientName;
        this.productTypeId = productTypeId;
        this.productTypeName = productTypeName;
        this.paperTypeId = paperTypeId;
        this.paperName = paperName;
        this.format = format;
        this.pageCount = pageCount;
        this.circulation = circulation;
        this.colorType = colorType;
        this.orderDate = orderDate;
        this.deadlineDate = deadlineDate;
        this.completionDate = completionDate;
        this.orderStatus = orderStatus;
        this.unitPriceSnap = unitPriceSnap;
        this.paperPriceSnap = paperPriceSnap;
        this.totalCost = totalCost;
        this.notes = notes;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.title = title;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderNumber='" + orderNumber + '\'' +
                ", clientName='" + clientName + '\'' +
                ", productTypeName='" + productTypeName + '\'' +
                ", totalCost=" + totalCost +
                '}';
    }
}
