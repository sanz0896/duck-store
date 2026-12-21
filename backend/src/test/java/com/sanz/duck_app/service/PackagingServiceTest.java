
package com.sanz.duck_app.service;

import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ProtectionType;
import com.sanz.duck_app.constant.enums.ShippingMode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PackagingServiceTest {

    private final PackagingService packagingService = new PackagingService();

    @Test
    void shouldReturnWoodForXLargeAndLargeDucks() {
        assertEquals(PackageType.WOOD, packagingService.getPackageType(DuckSize.XLARGE));
        assertEquals(PackageType.WOOD, packagingService.getPackageType(DuckSize.LARGE));
    }

    @Test
    void shouldReturnCardboardForMediumDucks() {
        assertEquals(PackageType.CARDBOARD, packagingService.getPackageType(DuckSize.MEDIUM));
    }

    @Test
    void shouldReturnPlasticForSmallAndXSmallDucks() {
        assertEquals(PackageType.PLASTIC, packagingService.getPackageType(DuckSize.SMALL));
        assertEquals(PackageType.PLASTIC, packagingService.getPackageType(DuckSize.XSMALL));
    }

    @Test
    void shouldUsePolystyreneBallsForLandShipping() {
        assertEquals(List.of(ProtectionType.POLYSTYRENE_BALLS), packagingService.getProtectionTypes(ShippingMode.LAND, PackageType.WOOD));
        assertEquals(List.of(ProtectionType.POLYSTYRENE_BALLS), packagingService.getProtectionTypes(ShippingMode.LAND, PackageType.CARDBOARD));
        assertEquals(List.of(ProtectionType.POLYSTYRENE_BALLS), packagingService.getProtectionTypes(ShippingMode.LAND, PackageType.PLASTIC));
    }

    @Test
    void shouldUseMoistureBeadsAndBubbleWrapForSeaShipping() {
        assertEquals(List.of(ProtectionType.MOISTURE_ABSORBING_BEADS, ProtectionType.BUBBLE_WRAP_BAGS), packagingService.getProtectionTypes(ShippingMode.SEA, PackageType.WOOD));
        assertEquals(List.of(ProtectionType.MOISTURE_ABSORBING_BEADS, ProtectionType.BUBBLE_WRAP_BAGS), packagingService.getProtectionTypes(ShippingMode.SEA, PackageType.CARDBOARD));
        assertEquals(List.of(ProtectionType.MOISTURE_ABSORBING_BEADS, ProtectionType.BUBBLE_WRAP_BAGS), packagingService.getProtectionTypes(ShippingMode.SEA, PackageType.PLASTIC));
    }

    @Test
    void shouldUsePolystyreneForAirShippingWithWoodOrCardboard() {
        assertEquals(List.of(ProtectionType.POLYSTYRENE_BALLS), packagingService.getProtectionTypes(ShippingMode.AIR, PackageType.WOOD));
        assertEquals(List.of(ProtectionType.POLYSTYRENE_BALLS), packagingService.getProtectionTypes(ShippingMode.AIR, PackageType.CARDBOARD));
    }

    @Test
    void shouldUseBubbleWrapForAirShippingWithPlastic() {
        assertEquals(List.of(ProtectionType.BUBBLE_WRAP_BAGS), packagingService.getProtectionTypes(ShippingMode.AIR, PackageType.PLASTIC));
    }
}
