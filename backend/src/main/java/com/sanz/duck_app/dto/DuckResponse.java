
package com.sanz.duck_app.dto;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;

import java.math.BigDecimal;

public record DuckResponse(
        Integer id,
        DuckColor color,
        DuckSize size,
        BigDecimal price,
        Integer quantity
) {
}
