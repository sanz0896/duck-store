
package com.sanz.duck_app.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ShippingMode;
import com.sanz.duck_app.dto.PriceBreakdownItem;
import com.sanz.duck_app.dto.PricingResult;
import com.sanz.duck_app.strategy.ShippingStrategyResolver;

@Service
public class PricingService {

    private static final BigDecimal QUANTITY_DISCOUNT_RATE =
            new BigDecimal("0.20");

    private static final BigDecimal WOOD_CHARGE_RATE =
            new BigDecimal("0.05");

    private static final BigDecimal PLASTIC_CHARGE_RATE =
            new BigDecimal("0.10");

    private static final BigDecimal CARDBOARD_DISCOUNT_RATE =
            new BigDecimal("0.01");

    private static final BigDecimal USA_SURCHARGE_RATE =
            new BigDecimal("0.18");

    private static final BigDecimal BOLIVIA_SURCHARGE_RATE =
            new BigDecimal("0.13");

    private static final BigDecimal INDIA_SURCHARGE_RATE =
            new BigDecimal("0.19");

    private static final BigDecimal OTHER_COUNTRY_SURCHARGE_RATE =
            new BigDecimal("0.15");

    private final ShippingStrategyResolver shippingStrategyResolver;

    public PricingService(
            ShippingStrategyResolver shippingStrategyResolver) {
        this.shippingStrategyResolver = shippingStrategyResolver;
    }

    public PricingResult calculatePrice(
            BigDecimal unitPrice,
            Integer quantity,
            PackageType packageType,
            String destinationCountry,
            ShippingMode shippingMode) {

        BigDecimal baseCost = unitPrice.multiply(
                BigDecimal.valueOf(quantity));

        List<PriceBreakdownItem> breakdown = new ArrayList<>();

        BigDecimal total = baseCost;

        // Quantity discount
        if (quantity > 100) {
            BigDecimal discount = calculatePercentage(
                    baseCost, QUANTITY_DISCOUNT_RATE);

            total = addAdjustment(
                    breakdown, total,
                    "Quantity discount (20%)",
                    discount.negate());
        }

        // Packaging adjustment
        BigDecimal packagingRate = switch (packageType) {
            case WOOD -> WOOD_CHARGE_RATE;
            case PLASTIC -> PLASTIC_CHARGE_RATE;
            case CARDBOARD -> CARDBOARD_DISCOUNT_RATE.negate();
        };

        BigDecimal packagingAdjustment = calculatePercentage(
                baseCost, packagingRate);

        total = addAdjustment(
                breakdown, total,
                "Packaging adjustment (" + packageType + ")",
                packagingAdjustment);

        // Country surcharge
        BigDecimal countryRate = getCountrySurcharge(destinationCountry);

        BigDecimal countryAdjustment = calculatePercentage(
                baseCost, countryRate);

        total = addAdjustment(
                breakdown, total,
                "Country surcharge (" + destinationCountry + ")",
                countryAdjustment);

        // Shipping charge
        BigDecimal shippingCost = shippingStrategyResolver
                .resolve(shippingMode)
                .calculateShippingCost(quantity);

        total = addAdjustment(
                breakdown, total,
                "Shipping charge (" + shippingMode + ")",
                shippingCost);

        return new PricingResult(
                unitPrice,
                baseCost,
                List.copyOf(breakdown),
                total.setScale(2, RoundingMode.HALF_UP)
        );
    }

    private BigDecimal calculatePercentage(
            BigDecimal amount,
            BigDecimal rate) {

        return amount.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal addAdjustment(
            List<PriceBreakdownItem> breakdown,
            BigDecimal currentTotal,
            String description,
            BigDecimal amount) {

        breakdown.add(new PriceBreakdownItem(description, amount));

        return currentTotal.add(amount);
    }

    private BigDecimal getCountrySurcharge(String country) {

        return switch (country.trim().toUpperCase()) {
            case "USA", "UNITED STATES" -> USA_SURCHARGE_RATE;
            case "BOLIVIA" -> BOLIVIA_SURCHARGE_RATE;
            case "INDIA" -> INDIA_SURCHARGE_RATE;
            default -> OTHER_COUNTRY_SURCHARGE_RATE;
        };
    }
}
