
package com.sanz.duck_app.service;

import com.sanz.duck_app.config.PricingProperties;
import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ShippingMode;
import com.sanz.duck_app.dto.PricingResult;
import com.sanz.duck_app.strategy.ShippingCostStrategy;
import com.sanz.duck_app.strategy.ShippingStrategyResolver;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PricingServiceTest {

    private ShippingStrategyResolver shippingStrategyResolver;
    private ShippingCostStrategy shippingCostStrategy;
    private PricingService pricingService;

    @BeforeEach
    void setUp() {
        shippingStrategyResolver = mock(ShippingStrategyResolver.class);
        shippingCostStrategy = mock(ShippingCostStrategy.class);

        PricingProperties pricingProperties = new PricingProperties();
        pricingProperties.setQuantityDiscountRate(new BigDecimal("0.20"));

        PricingProperties.Packaging packaging = new PricingProperties.Packaging();
        packaging.setWoodChargeRate(new BigDecimal("0.05"));
        packaging.setPlasticChargeRate(new BigDecimal("0.10"));
        packaging.setCardboardDiscountRate(new BigDecimal("0.01"));
        pricingProperties.setPackaging(packaging);

        PricingProperties.CountrySurcharge countrySurcharge = new PricingProperties.CountrySurcharge();
        countrySurcharge.setUsa(new BigDecimal("0.18"));
        countrySurcharge.setBolivia(new BigDecimal("0.13"));
        countrySurcharge.setIndia(new BigDecimal("0.19"));
        countrySurcharge.setDefaultRate(new BigDecimal("0.15"));
        pricingProperties.setCountrySurcharge(countrySurcharge);

        pricingService = new PricingService(shippingStrategyResolver, pricingProperties);

        when(shippingStrategyResolver.resolve(ShippingMode.LAND)).thenReturn(shippingCostStrategy);
        when(shippingStrategyResolver.resolve(ShippingMode.AIR)).thenReturn(shippingCostStrategy);
        when(shippingStrategyResolver.resolve(ShippingMode.SEA)).thenReturn(shippingCostStrategy);
    }

    @Test
    void shouldCalculatePriceWithWoodPackagingAndIndiaSurcharge() {

        when(shippingCostStrategy.calculateShippingCost(150)).thenReturn(new BigDecimal("1500.00"));

        PricingResult result = pricingService.calculatePrice(new BigDecimal("20.00"), 150, PackageType.WOOD, "India", ShippingMode.LAND);

        // Base = 3000
        // Quantity discount = -600
        // Wood = +150
        // India = +570
        // Shipping = +1500
        assertEquals(new BigDecimal("4620.00"), result.total());
    }

    @Test
    void shouldNotApplyQuantityDiscountWhenQuantityIs100() {

        when(shippingCostStrategy.calculateShippingCost(100)).thenReturn(new BigDecimal("1000.00"));

        PricingResult result = pricingService.calculatePrice(new BigDecimal("20.00"), 100, PackageType.WOOD, "India", ShippingMode.LAND);

        // Base = 2000
        // Wood = +100
        // India = +380
        // Shipping = +1000
        assertEquals(new BigDecimal("3480.00"), result.total());
    }

    @Test
    void shouldApplyPlasticPackagingCharge() {

        when(shippingCostStrategy.calculateShippingCost(10)).thenReturn(new BigDecimal("100.00"));

        PricingResult result = pricingService.calculatePrice(new BigDecimal("100.00"), 10, PackageType.PLASTIC, "USA", ShippingMode.LAND);

        // Base = 1000
        // Plastic = +100
        // USA = +180
        // Shipping = +100
        assertEquals(new BigDecimal("1380.00"), result.total());
    }

    @Test
    void shouldApplyCardboardDiscount() {

        when(shippingCostStrategy.calculateShippingCost(10)).thenReturn(new BigDecimal("100.00"));

        PricingResult result = pricingService.calculatePrice(new BigDecimal("100.00"), 10, PackageType.CARDBOARD, "India", ShippingMode.LAND);

        // Base = 1000
        // Cardboard = -10
        // India = +190
        // Shipping = +100
        assertEquals(new BigDecimal("1280.00"), result.total());
    }

    @Test
    void shouldApplyOtherCountrySurcharge() {

        when(shippingCostStrategy.calculateShippingCost(10)).thenReturn(new BigDecimal("100.00"));

        PricingResult result = pricingService.calculatePrice(new BigDecimal("100.00"), 10, PackageType.WOOD, "Canada", ShippingMode.LAND);

        // Base = 1000
        // Wood = +50
        // Other country = +150
        // Shipping = +100
        assertEquals(new BigDecimal("1300.00"), result.total());
    }
}
