package com.example.td5spring.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.td5spring.dto.StockMovementRequest;
import com.example.td5spring.dto.StockResponse;
import com.example.td5spring.entity.Ingredient;
import com.example.td5spring.entity.StockMovement;
import com.example.td5spring.repository.StockMovementRepository;
import com.example.td5spring.service.IngredientService;

import java.sql.SQLException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/ingredients")
public class IngredientController {
    private final IngredientService service;
    private final StockMovementRepository stockMovementRepository;

    public IngredientController(IngredientService service, StockMovementRepository stockMovementRepository) {
        this.service = service;
        this.stockMovementRepository = stockMovementRepository;
    }

    @GetMapping
    public List<Ingredient> all() throws SQLException {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable int id) throws SQLException {
        Ingredient ing = service.getById(id);
        if (ing == null) return ResponseEntity.status(404).body("Ingredient.id=" + id + " is not found");
        return ResponseEntity.ok(ing);
    }

    @GetMapping("/{id}/stock")
    public ResponseEntity<?> stock(@PathVariable int id,
                                   @RequestParam(required = false) String unit,
                                   @RequestParam(required = false) String at) throws SQLException {
        if (unit == null || at == null) {
            return ResponseEntity.status(400)
                    .body("Either mandatory query parameter `at` or `unit` is not provided.");
        }
        Ingredient ing = service.getById(id);
        if (ing == null) return ResponseEntity.status(404).body("Ingredient.id=" + id + " is not found");

        Instant instant;
        try {
            instant = Instant.parse(at);
        } catch (DateTimeParseException e) {
            return ResponseEntity.status(400)
                    .body("Query parameter `at` must be in ISO-8601 format, e.g. 2026-03-27T14:00:00Z");
        }

        double value = service.getStockAt(id, instant);
        return ResponseEntity.ok(new StockResponse(unit, value));
    }

    @GetMapping("/{id}/stockMovements")
    public ResponseEntity<?> getStockMovements(
            @PathVariable int id,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) throws SQLException {

        Ingredient ing = service.getById(id);
        if (ing == null)
            return ResponseEntity.status(404).body("Ingredient.id=" + id + " is not found");

        Instant fromInstant;
        Instant toInstant;
        try {
            fromInstant = Instant.parse(from);
            toInstant = Instant.parse(to);
        } catch (Exception e) {
            return ResponseEntity.status(400)
                    .body("Parameters `from` and `to` must be ISO-8601 format, e.g. 2026-01-01T00:00:00Z");
        }

        List<StockMovement> movements =
                stockMovementRepository.findByIngredientIdBetween(id, fromInstant, toInstant);
        return ResponseEntity.ok(movements);
    }

    @PostMapping("/{id}/stockMovements")
    public ResponseEntity<?> addStockMovements(
            @PathVariable int id,
            @RequestBody(required = false) List<StockMovementRequest> movements) throws SQLException {

        if (movements == null || movements.isEmpty())
            return ResponseEntity.status(400).body("Request body must contain a list of stock movements");

        Ingredient ing = service.getById(id);
        if (ing == null)
            return ResponseEntity.status(404).body("Ingredient.id=" + id + " is not found");

        List<StockMovement> created = stockMovementRepository.insertAll(id, movements);
        return ResponseEntity.ok(created);
    }
}