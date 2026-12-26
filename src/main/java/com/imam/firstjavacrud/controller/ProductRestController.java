package com.imam.firstjavacrud.controller;

import com.imam.firstjavacrud.model.Product;
import com.imam.firstjavacrud.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    private final ProductRepository repository;

    public ProductRestController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Product> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return findProduct(id);
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        Product saved = repository.save(product);

        return ResponseEntity
                .created(URI.create("/api/products/" + saved.getId()))
                .body(saved);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id,
                          @RequestBody ProductRequest request) {
        Product product = findProduct(id);
        applyRequest(product, request);
        return repository.save(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(findProduct(id));
        return ResponseEntity.noContent().build();
    }

    private Product findProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void applyRequest(Product product, ProductRequest request) {
        if (request.name() == null || request.name().isBlank()
                || request.name().length() > 120
                || request.category() == null || request.category().isBlank()
                || request.category().length() > 80
                || request.price() == null
                || request.price().signum() < 0
                || request.price().stripTrailingZeros().scale() > 2
                || request.price().compareTo(new BigDecimal("10000000000")) >= 0
                || request.stock() == null || request.stock() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid product details");
        }

        product.setName(request.name().trim());
        product.setCategory(request.category().trim());
        product.setPrice(request.price());
        product.setStock(request.stock());
    }

    public record ProductRequest(
            String name,
            String category,
            BigDecimal price,
            Integer stock
    ) {}
}