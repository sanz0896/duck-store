
package com.sanz.duck_app.strategy;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.sanz.duck_app.config.ShippingProperties;

@Component("AIR")
public class AirShippingStrategy implements ShippingCostStrategy {

    private final ShippingProperties shippingProperties;

    public AirShippingStrategy(ShippingProperties shippingProperties) {
        this.shippingProperties = shippingProperties;
    }

    @Override
    public BigDecimal calculateShippingCost(Integer quantity) {

        BigDecimal shippingCost = shippingProperties.getAirCostPerUnit().multiply(BigDecimal.valueOf(quantity));

        if (quantity > shippingProperties.getAirDiscountThreshold()) {
            shippingCost = shippingCost.multiply(shippingProperties.getAirDiscountMultiplier());
        }

        return shippingCost;
    }
}
