
package com.sanz.duck_app.dto;

import java.math.BigDecimal;

public record PriceBreakdownItem(
        String description,
        BigDecimal amount
) {
}
