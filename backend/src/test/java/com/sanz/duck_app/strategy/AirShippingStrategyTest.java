
package com.sanz.duck_app.strategy;

import com.sanz.duck_app.config.ShippingProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AirShippingStrategyTest {

    private ShippingProperties createProperties() {
        ShippingProperties properties = mock(ShippingProperties.class);
        when(properties.getAirCostPerUnit()).thenReturn(new BigDecimal("30.00"));
        when(properties.getAirDiscountThreshold()).thenReturn(1000);
        when(properties.getAirDiscountMultiplier()).thenReturn(new BigDecimal("0.85"));
        return properties;
    }

    @Test
    void shouldCalculateAirShippingWithoutDiscountAtThreshold() {
        AirShippingStrategy strategy = new AirShippingStrategy(createProperties());

        assertEquals(new BigDecimal("30000.00"), strategy.calculateShippingCost(1000));
    }

    @Test
    void shouldApplyFifteenPercentDiscountAboveThreshold() {
        AirShippingStrategy strategy = new AirShippingStrategy(createProperties());

        assertEquals(0, new BigDecimal("30600.00").compareTo(strategy.calculateShippingCost(1200)));
    }

    @Test
    void shouldCalculateAirShippingForSmallQuantity() {
        AirShippingStrategy strategy = new AirShippingStrategy(createProperties());

        assertEquals(new BigDecimal("300.00"), strategy.calculateShippingCost(10));
    }
}
