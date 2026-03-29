package com.example.td5spring.controller;

import org.springframework.web.bind.annotation.*;
import com.example.td5spring.entity.Product;
import com.example.td5spring.service.ProductService;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service){ this.service = service; }

    @GetMapping
    public List<Product> all(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size) throws SQLException {
        if(page < 1 || size < 1) page = 1; // validation
        return service.getAll(page, size);
    }
}
