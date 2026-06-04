package ru.kafpin10.lab_6kursovic.model;

import java.math.BigDecimal;

public class PaperType {
    private Integer paperTypeId;
    private String paperName;
    private Integer grammage;
    private BigDecimal pricePerSheet;
    private Boolean isActive;

    public PaperType(Integer paperTypeId, String paperName,
                     Integer grammage, BigDecimal pricePerSheet, Boolean isActive) {
        this.paperTypeId = paperTypeId;
        this.paperName = paperName;
        this.grammage = grammage;
        this.pricePerSheet = pricePerSheet;
        this.isActive = isActive;
    }


    public Integer getPaperTypeId() { return paperTypeId; }
    public void setPaperTypeId(Integer paperTypeId) { this.paperTypeId = paperTypeId; }
    public String getPaperName() { return paperName; }
    public void setPaperName(String paperName) { this.paperName = paperName; }
    public Integer getGrammage() { return grammage; }
    public void setGrammage(Integer grammage) { this.grammage = grammage; }
    public BigDecimal getPricePerSheet() { return pricePerSheet; }
    public void setPricePerSheet(BigDecimal pricePerSheet) { this.pricePerSheet = pricePerSheet; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    @Override
    public String toString() {
        if (paperName == null || paperName.trim().isEmpty()) {
            return "Тип бумаги #" + paperTypeId;
        }
        if (grammage != null && grammage > 0) {
            return paperName + " (" + grammage + " г/м²)";
        }
        return paperName;
    }
}