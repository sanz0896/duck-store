
package com.sanz.duck_app.strategy;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.sanz.duck_app.config.ShippingProperties;

@Component("LAND")
public class LandShippingStrategy implements ShippingCostStrategy {

    private final ShippingProperties shippingProperties;

    public LandShippingStrategy(ShippingProperties shippingProperties) {
        this.shippingProperties = shippingProperties;
    }

    @Override
    public BigDecimal calculateShippingCost(Integer quantity) {

        return shippingProperties.getLandCostPerUnit().multiply(BigDecimal.valueOf(quantity));
    }
}
