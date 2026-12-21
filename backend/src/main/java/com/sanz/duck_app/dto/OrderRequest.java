
package com.sanz.duck_app.dto;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.constant.enums.ShippingMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(

        @NotNull
        DuckColor color,

        @NotNull
        DuckSize size,

        @NotNull
        @Positive
        Integer quantity,

        @NotBlank
        String destinationCountry,

        @NotNull
        ShippingMode shippingMode

) {
}
