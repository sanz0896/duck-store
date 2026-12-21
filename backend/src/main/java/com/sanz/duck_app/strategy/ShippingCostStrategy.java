
package com.sanz.duck_app.strategy;

import java.math.BigDecimal;

public interface ShippingCostStrategy {

    BigDecimal calculateShippingCost(Integer quantity);
}
