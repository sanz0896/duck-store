
package com.sanz.duck_app.strategy;

import com.sanz.duck_app.config.ShippingProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SeaShippingStrategyTest {

    @Test
    void shouldReturnFlatSeaShippingCostRegardlessOfQuantity() {
        ShippingProperties properties = mock(ShippingProperties.class);
        when(properties.getSeaFlatCost()).thenReturn(new BigDecimal("400.00"));

        SeaShippingStrategy strategy = new SeaShippingStrategy(properties);

        assertEquals(new BigDecimal("400.00"), strategy.calculateShippingCost(1));
        assertEquals(new BigDecimal("400.00"), strategy.calculateShippingCost(500));
    }
}
