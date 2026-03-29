package com.example.td5spring.service;

import org.springframework.stereotype.Service;
import com.example.td5spring.entity.Product;
import com.example.td5spring.repository.ProductRepository;

import java.sql.SQLException;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;
    public ProductService(ProductRepository repo){ this.repo = repo; }

    public List<Product> getAll(int page, int size) throws SQLException { return repo.findAll(page, size); }
}
