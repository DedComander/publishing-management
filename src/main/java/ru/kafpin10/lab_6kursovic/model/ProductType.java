package ru.kafpin10.lab_6kursovic.model;

import java.math.BigDecimal;

public class ProductType {
    private Integer productTypeId;
    private String typeName;
    private String description;
    private BigDecimal basePrice;
    private Boolean isActive;

    public ProductType(Integer productTypeId, String typeName,
                       String description, BigDecimal basePrice, Boolean isActive) {
        this.productTypeId = productTypeId;
        this.typeName = typeName;
        this.description = description;
        this.basePrice = basePrice;
        this.isActive = isActive;
    }


    public Integer getProductTypeId() { return productTypeId; }
    public void setProductTypeId(Integer productTypeId) { this.productTypeId = productTypeId; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    @Override
    public String toString() {
        return typeName;
    }
}