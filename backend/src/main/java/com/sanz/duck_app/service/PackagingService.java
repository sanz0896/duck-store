
package com.sanz.duck_app.service;

import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ProtectionType;
import com.sanz.duck_app.constant.enums.ShippingMode;
import org.springframework.stereotype.Service;

import com.sanz.duck_app.constant.enums.DuckSize.*;
import java.util.List;

@Service
public class PackagingService {

    public PackageType getPackageType(DuckSize size) {

        return switch (size) {
            case XLARGE, LARGE -> PackageType.WOOD;
            case MEDIUM -> PackageType.CARDBOARD;
            case SMALL, XSMALL -> PackageType.PLASTIC;
        };
    }

    public List<ProtectionType> getProtectionTypes(
            ShippingMode shippingMode,
            PackageType packageType) {

        return switch (shippingMode) {

            case LAND -> List.of(
                    ProtectionType.POLYSTYRENE_BALLS
            );

            case SEA -> List.of(
                    ProtectionType.MOISTURE_ABSORBING_BEADS,
                    ProtectionType.BUBBLE_WRAP_BAGS
            );

            case AIR -> packageType == PackageType.PLASTIC
                    ? List.of(ProtectionType.BUBBLE_WRAP_BAGS)
                    : List.of(ProtectionType.POLYSTYRENE_BALLS);
        };
    }
}
