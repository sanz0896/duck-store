
package com.sanz.duck_app.strategy;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.sanz.duck_app.constant.enums.ShippingMode;

@Component
public class ShippingStrategyResolver {

    private final Map<String, ShippingCostStrategy> shippingStrategies;

    public ShippingStrategyResolver(
            Map<String, ShippingCostStrategy> shippingStrategies) {
        this.shippingStrategies = shippingStrategies;
    }

    public ShippingCostStrategy resolve(ShippingMode shippingMode) {

        ShippingCostStrategy strategy =
                shippingStrategies.get(shippingMode.name());

        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported shipping mode: " + shippingMode);
        }

        return strategy;
    }
}
