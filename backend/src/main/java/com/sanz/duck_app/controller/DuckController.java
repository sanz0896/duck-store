
package com.sanz.duck_app.controller;

import com.sanz.duck_app.dto.DuckRequest;
import com.sanz.duck_app.dto.DuckResponse;
import com.sanz.duck_app.dto.DuckUpdateRequest;
import com.sanz.duck_app.service.DuckService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/v1/ducks")
public class DuckController {

    private final DuckService duckService;

    public DuckController(DuckService duckService) {
        this.duckService = duckService;
    }

    // GET: List all active ducks
    @GetMapping
    public ResponseEntity<List<DuckResponse>> getAllDucks() {
        return ResponseEntity.ok(duckService.getAllDucks());
    }

    @PostMapping
    public ResponseEntity<DuckResponse> addDuck(@Valid @RequestBody DuckRequest request) {

        DuckResponse response = duckService.addDuck(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET: Get duck by ID
    @GetMapping("/{id}")
    public ResponseEntity<DuckResponse> getDuckById(@PathVariable Integer id) {

        return ResponseEntity.ok(duckService.getDuckById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DuckResponse> updateDuck(@PathVariable Integer id,@Valid @RequestBody DuckUpdateRequest request) {

        return ResponseEntity.ok(duckService.updateDuck(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDuck(@PathVariable Integer id) {

        duckService.deleteDuck(id);

        return ResponseEntity.noContent().build();
    }
}
