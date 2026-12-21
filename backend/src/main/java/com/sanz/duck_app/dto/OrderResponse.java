package com.sanz.duck_app.dto;

import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ProtectionType;
import com.sanz.duck_app.dto.PricingResult;

import java.util.List;

public record OrderResponse(
        PackageType packageType,
        List<ProtectionType> protectionTypes,
        PricingResult pricingResult
) {}