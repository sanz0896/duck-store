
package com.sanz.duck_app.strategy;

import com.sanz.duck_app.constant.enums.ShippingMode;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ShippingStrategyResolverTest {

    @Test
    void shouldResolveLandStrategy() {
        ShippingCostStrategy land = quantity -> java.math.BigDecimal.TEN;
        ShippingStrategyResolver resolver = new ShippingStrategyResolver(Map.of("LAND", land));

        assertSame(land, resolver.resolve(ShippingMode.LAND));
    }

    @Test
    void shouldResolveAirStrategy() {
        ShippingCostStrategy air = quantity -> java.math.BigDecimal.TEN;
        ShippingStrategyResolver resolver = new ShippingStrategyResolver(Map.of("AIR", air));

        assertSame(air, resolver.resolve(ShippingMode.AIR));
    }

    @Test
    void shouldResolveSeaStrategy() {
        ShippingCostStrategy sea = quantity -> java.math.BigDecimal.TEN;
        ShippingStrategyResolver resolver = new ShippingStrategyResolver(Map.of("SEA", sea));

        assertSame(sea, resolver.resolve(ShippingMode.SEA));
    }
}
