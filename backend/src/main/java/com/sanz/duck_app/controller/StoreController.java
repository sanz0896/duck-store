
package com.sanz.duck_app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sanz.duck_app.dto.OrderRequest;
import com.sanz.duck_app.dto.OrderResponse;
import com.sanz.duck_app.service.StoreService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/store")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = storeService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
