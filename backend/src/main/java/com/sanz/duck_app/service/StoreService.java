
package com.sanz.duck_app.service;

import org.springframework.stereotype.Service;

import com.sanz.duck_app.constant.enums.PackageType;
import com.sanz.duck_app.constant.enums.ProtectionType;
import com.sanz.duck_app.dto.OrderRequest;
import com.sanz.duck_app.dto.OrderResponse;
import com.sanz.duck_app.dto.PricingResult;
import com.sanz.duck_app.entity.Duck;
import com.sanz.duck_app.exception.DuckNotFoundException;
import com.sanz.duck_app.repository.DuckRepository;

import java.util.List;

@Service
public class StoreService {

    private final DuckRepository duckRepository;
    private final PackagingService packagingService;
    private final PricingService pricingService;

    public StoreService(
            DuckRepository duckRepository,
            PackagingService packagingService,
            PricingService pricingService) {
        this.duckRepository = duckRepository;
        this.packagingService = packagingService;
        this.pricingService = pricingService;
    }

    public OrderResponse placeOrder(OrderRequest request) {

        Duck duck = duckRepository.findFirstByColorAndSizeAndDeletedFalseOrderByPriceAsc(request.color(), request.size())
                .orElseThrow(() -> new DuckNotFoundException("No active duck found for the requested color and size"));

        PackageType packageType = packagingService.getPackageType(request.size());

        List<ProtectionType> protectionTypes = packagingService.getProtectionTypes(request.shippingMode(), packageType);

        PricingResult pricingResult = pricingService.calculatePrice(duck.getPrice(), request.quantity(), packageType,
                request.destinationCountry(), request.shippingMode());

        return new OrderResponse(packageType, protectionTypes, pricingResult);
    }
}
