
package com.sanz.duck_app.dto;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DuckRequest(

        @NotNull(message = "Duck color is required")
        DuckColor color,

        @NotNull(message = "Duck size is required")
        DuckSize size,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.00", message = "Price must be zero or greater")
        @Digits(integer = 8, fraction = 2, message = "Price must have at most 2 decimal places")
        BigDecimal price,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity

) {
}
