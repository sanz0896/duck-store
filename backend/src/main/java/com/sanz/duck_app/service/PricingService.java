
package com.sanz.duck_app.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sanz.duck_app.config.PricingProperties;
import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ShippingMode;
import com.sanz.duck_app.dto.PriceBreakdownItem;
import com.sanz.duck_app.dto.PricingResult;
import com.sanz.duck_app.strategy.ShippingStrategyResolver;

@Service
public class PricingService {

    private final ShippingStrategyResolver shippingStrategyResolver;
    private final PricingProperties pricingProperties;

    public PricingService(ShippingStrategyResolver shippingStrategyResolver, PricingProperties pricingProperties) {
        this.shippingStrategyResolver = shippingStrategyResolver;
        this.pricingProperties = pricingProperties;
    }

    public PricingResult calculatePrice(BigDecimal unitPrice, Integer quantity, PackageType packageType, String destinationCountry, ShippingMode shippingMode) {

        BigDecimal baseCost = unitPrice.multiply(BigDecimal.valueOf(quantity));
        List<PriceBreakdownItem> breakdown = new ArrayList<>();
        BigDecimal total = baseCost;

        // Quantity discount
        if (quantity > 100) {
            BigDecimal discount = calculatePercentage(baseCost, pricingProperties.getQuantityDiscountRate());
            total = addAdjustment(breakdown, total, "Quantity discount (" + pricingProperties.getQuantityDiscountRate().multiply(BigDecimal.valueOf(100)) + "%)", discount.negate());
        }

        // Packaging adjustment
        BigDecimal packagingRate = switch (packageType) {
            case WOOD -> pricingProperties.getPackaging().getWoodChargeRate();
            case PLASTIC -> pricingProperties.getPackaging().getPlasticChargeRate();
            case CARDBOARD -> pricingProperties.getPackaging().getCardboardDiscountRate().negate();
        };

        BigDecimal packagingAdjustment = calculatePercentage(baseCost, packagingRate);
        total = addAdjustment(breakdown, total, "Packaging adjustment (" + packageType + ")", packagingAdjustment);

        BigDecimal countryRate = getCountrySurcharge(destinationCountry);
        BigDecimal countryAdjustment = calculatePercentage(baseCost, countryRate);
        total = addAdjustment(breakdown, total, "Country surcharge (" + destinationCountry + ")", countryAdjustment);

        BigDecimal shippingCost = shippingStrategyResolver.resolve(shippingMode).calculateShippingCost(quantity);
        total = addAdjustment(breakdown, total, "Shipping charge (" + shippingMode + ")", shippingCost);

        return new PricingResult(unitPrice, baseCost, List.copyOf(breakdown), total.setScale(2, RoundingMode.HALF_UP));
    }

    private BigDecimal calculatePercentage(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal addAdjustment(List<PriceBreakdownItem> breakdown, BigDecimal currentTotal, String description, BigDecimal amount) {
        breakdown.add(new PriceBreakdownItem(description, amount));
        return currentTotal.add(amount);
    }

    private BigDecimal getCountrySurcharge(String country) {
        return switch (country.trim().toUpperCase()) {
            case "USA", "UNITED STATES" -> pricingProperties.getCountrySurcharge().getUsa();
            case "BOLIVIA" -> pricingProperties.getCountrySurcharge().getBolivia();
            case "INDIA" -> pricingProperties.getCountrySurcharge().getIndia();
            default -> pricingProperties.getCountrySurcharge().getDefaultRate();
        };
    }
}
