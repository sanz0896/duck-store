package com.sanz.duck_app.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "store.shipping")
public class ShippingProperties {

    private BigDecimal landCostPerUnit;
    private BigDecimal airCostPerUnit;
    private BigDecimal seaFlatCost;
    private BigDecimal airDiscountMultiplier;
    private Integer airDiscountThreshold;

    public BigDecimal getLandCostPerUnit() {
        return landCostPerUnit;
    }

    public void setLandCostPerUnit(BigDecimal landCostPerUnit) {
        this.landCostPerUnit = landCostPerUnit;
    }

    public BigDecimal getAirCostPerUnit() {
        return airCostPerUnit;
    }

    public void setAirCostPerUnit(BigDecimal airCostPerUnit) {
        this.airCostPerUnit = airCostPerUnit;
    }

    public BigDecimal getSeaFlatCost() {
        return seaFlatCost;
    }

    public void setSeaFlatCost(BigDecimal seaFlatCost) {
        this.seaFlatCost = seaFlatCost;
    }

    public BigDecimal getAirDiscountMultiplier() {
        return airDiscountMultiplier;
    }

    public void setAirDiscountMultiplier(BigDecimal airDiscountMultiplier) {
        this.airDiscountMultiplier = airDiscountMultiplier;
    }

    public Integer getAirDiscountThreshold() {
        return airDiscountThreshold;
    }

    public void setAirDiscountThreshold(Integer airDiscountThreshold) {
        this.airDiscountThreshold = airDiscountThreshold;
    }
}