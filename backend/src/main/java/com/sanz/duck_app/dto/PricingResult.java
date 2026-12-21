
package com.sanz.duck_app.dto;

import java.math.BigDecimal;
import java.util.List;

public record PricingResult(
        BigDecimal unitPrice,
        BigDecimal baseCost,
        List<PriceBreakdownItem> breakdown,
        BigDecimal total
) {
}
