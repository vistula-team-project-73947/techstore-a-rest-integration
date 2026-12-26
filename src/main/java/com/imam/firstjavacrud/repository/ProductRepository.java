package com.imam.firstjavacrud.repository;

import com.imam.firstjavacrud.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository 
        extends JpaRepository<Product, Long> {
}