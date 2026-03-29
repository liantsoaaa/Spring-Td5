package com.example.td5spring.entity;

import java.time.Instant;

public record Product(Integer id, String name, Double price, Instant creationDate) {}
