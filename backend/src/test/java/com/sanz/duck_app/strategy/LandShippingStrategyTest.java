
package com.sanz.duck_app.strategy;

import com.sanz.duck_app.config.ShippingProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LandShippingStrategyTest {

    @Test
    void shouldCalculateLandShippingCostPerUnit() {
        ShippingProperties properties = mock(ShippingProperties.class);
        when(properties.getLandCostPerUnit()).thenReturn(new BigDecimal("10.00"));

        LandShippingStrategy strategy = new LandShippingStrategy(properties);

        assertEquals(new BigDecimal("1500.00"), strategy.calculateShippingCost(150));
    }
}
