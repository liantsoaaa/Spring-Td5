package com.example.td5spring.controller;

import org.springframework.web.bind.annotation.*;
import com.example.td5spring.entity.Category;
import com.example.td5spring.repository.CategoryRepository;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryRepository repo;

    public CategoryController(CategoryRepository repo){ this.repo = repo; }

    @GetMapping
    public List<Category> all() throws SQLException { return repo.findAll(); }
}
