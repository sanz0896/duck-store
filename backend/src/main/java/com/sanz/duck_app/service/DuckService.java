
package com.sanz.duck_app.service;

import com.sanz.duck_app.dto.DuckRequest;
import com.sanz.duck_app.dto.DuckResponse;
import com.sanz.duck_app.dto.DuckUpdateRequest;
import com.sanz.duck_app.entity.Duck;
import com.sanz.duck_app.exception.DuckNotFoundException;
import com.sanz.duck_app.repository.DuckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DuckService {

    private final DuckRepository duckRepository;

    public DuckService(DuckRepository duckRepository) {
        this.duckRepository = duckRepository;
    }

    // 1. Get all active ducks
    @Transactional(readOnly = true)
    public List<DuckResponse> getAllDucks() {
        return duckRepository.findByDeletedFalseOrderByQuantityAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 2. Add a duck or merge its quantity
    @Transactional
    public DuckResponse addDuck(DuckRequest request) {

        duckRepository.addOrMergeDuck( request.color().name(), request.size().name(), request.price(), request.quantity());

        Duck duck = duckRepository.findByColorAndSizeAndPrice(request.color(), request.size(), request.price())
                .orElseThrow(() -> new IllegalStateException("Duck not found after adding"));

        return toResponse(duck);
    }

    // 3. Get duck by ID
    @Transactional(readOnly = true)
    public DuckResponse getDuckById(Integer id) {
        Duck duck = getActiveDuck(id);
        return toResponse(duck);
    }

    // 4. Update price and quantity
    @Transactional
    public DuckResponse updateDuck(Integer id, DuckUpdateRequest request) {

        Duck duck = getActiveDuck(id);

        duck.setPrice(request.price());
        duck.setQuantity(request.quantity());

        return toResponse(duckRepository.save(duck));
    }

    @Transactional
    public void deleteDuck(Integer id) {
        Duck duck = getActiveDuck(id);
        duck.setDeleted(true);
        duckRepository.save(duck);
    }

    private Duck getActiveDuck(Integer id) {
        return duckRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->new DuckNotFoundException("Duck not found with ID: " + id ));
    }

    private DuckResponse toResponse(Duck duck) {
        return new DuckResponse( duck.getId(), duck.getColor(),duck.getSize(),duck.getPrice(), duck.getQuantity());
    }


}
