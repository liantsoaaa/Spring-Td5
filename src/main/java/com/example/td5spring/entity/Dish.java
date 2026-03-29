package com.example.td5spring.entity;

import java.util.List;

public record Dish(Integer id, String name, Double price, List<Ingredient> ingredients) {}
