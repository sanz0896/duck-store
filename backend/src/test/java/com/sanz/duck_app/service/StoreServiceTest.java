
package com.sanz.duck_app.service;

import com.sanz.duck_app.constant.enums.DuckColor;
import com.sanz.duck_app.constant.enums.DuckSize;
import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ProtectionType;
import com.sanz.duck_app.constant.enums.ShippingMode;
import com.sanz.duck_app.dto.OrderRequest;
import com.sanz.duck_app.dto.OrderResponse;
import com.sanz.duck_app.dto.PricingResult;
import com.sanz.duck_app.entity.Duck;
import com.sanz.duck_app.exception.DuckNotFoundException;
import com.sanz.duck_app.repository.DuckRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    private DuckRepository duckRepository;

    @Mock
    private PackagingService packagingService;

    @Mock
    private PricingService pricingService;

    @InjectMocks
    private StoreService storeService;

    private OrderRequest request;
    private Duck duck;
    private PricingResult pricingResult;

    @BeforeEach
    void setUp() {
        request = new OrderRequest(DuckColor.RED, DuckSize.LARGE, 150, "India", ShippingMode.LAND);
        duck = mock(Duck.class);
        pricingResult = new PricingResult(new BigDecimal("12.50"), new BigDecimal("1875.00"), List.of(), new BigDecimal("2000.00"));
    }

    @Test
    void shouldReturnOrderResponseWithPackagingAndPricingDetails() {
        when(duck.getPrice()).thenReturn(new BigDecimal("12.50"));
        when(duckRepository.findFirstByColorAndSizeAndDeletedFalseOrderByPriceAsc(DuckColor.RED, DuckSize.LARGE)).thenReturn(Optional.of(duck));
        when(packagingService.getPackageType(DuckSize.LARGE)).thenReturn(PackageType.WOOD);
        when(packagingService.getProtectionTypes(ShippingMode.LAND, PackageType.WOOD)).thenReturn(List.of(ProtectionType.POLYSTYRENE_BALLS));
        when(pricingService.calculatePrice(new BigDecimal("12.50"), 150, PackageType.WOOD, "India", ShippingMode.LAND)).thenReturn(pricingResult);

        OrderResponse response = storeService.placeOrder(request);

        assertEquals(PackageType.WOOD, response.packageType());
        assertEquals(List.of(ProtectionType.POLYSTYRENE_BALLS), response.protectionTypes());
        assertEquals(pricingResult, response.pricingResult());
        verify(duckRepository).findFirstByColorAndSizeAndDeletedFalseOrderByPriceAsc(DuckColor.RED, DuckSize.LARGE);
        verify(pricingService).calculatePrice(new BigDecimal("12.50"), 150, PackageType.WOOD, "India", ShippingMode.LAND);
    }

    @Test
    void shouldThrowExceptionWhenNoActiveDuckIsAvailable() {
        when(duckRepository.findFirstByColorAndSizeAndDeletedFalseOrderByPriceAsc(DuckColor.RED, DuckSize.LARGE)).thenReturn(Optional.empty());

        assertThrows(DuckNotFoundException.class, () -> storeService.placeOrder(request));

        verifyNoInteractions(packagingService, pricingService);
    }


    @Test
    void shouldUseSelectedDuckPriceForPricing() {
        when(duckRepository.findFirstByColorAndSizeAndDeletedFalseOrderByPriceAsc(DuckColor.RED, DuckSize.LARGE)).thenReturn(Optional.of(duck));
        when(duck.getPrice()).thenReturn(new BigDecimal("12.50"));
        when(packagingService.getPackageType(DuckSize.LARGE)).thenReturn(PackageType.WOOD);
        when(packagingService.getProtectionTypes(ShippingMode.LAND, PackageType.WOOD)).thenReturn(List.of(ProtectionType.POLYSTYRENE_BALLS));
        when(pricingService.calculatePrice(any(), anyInt(), any(), anyString(), any())).thenReturn(pricingResult);

        storeService.placeOrder(request);

        verify(pricingService).calculatePrice(eq(new BigDecimal("12.50")), eq(150), eq(PackageType.WOOD), eq("India"), eq(ShippingMode.LAND));
    }

}
