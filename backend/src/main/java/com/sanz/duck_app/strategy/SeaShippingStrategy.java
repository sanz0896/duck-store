package com.sanz.duck_app.strategy;

import java.math.BigDecimal;

import com.sanz.duck_app.strategy.ShippingCostStrategy;
import org.springframework.stereotype.Component;

import com.sanz.duck_app.config.ShippingProperties;

@Component("SEA")
public class SeaShippingStrategy implements ShippingCostStrategy {

    private final ShippingProperties shippingProperties;

    public SeaShippingStrategy(ShippingProperties shippingProperties) {
        this.shippingProperties = shippingProperties;
    }

    @Override
    public BigDecimal calculateShippingCost(Integer quantity) {
        return shippingProperties.getSeaFlatCost();
    }
}