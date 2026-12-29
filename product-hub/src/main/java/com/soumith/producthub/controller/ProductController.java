package com.soumith.producthub.controller;

import com.soumith.producthub.client.FakeStoreClient;
import com.soumith.producthub.dto.*;
import com.soumith.producthub.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service=service; }
    @PostMapping("/products") public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse saved=service.create(request); return ResponseEntity.created(URI.create("/api/products/"+saved.id())).body(saved);
    }
    @GetMapping("/products") public Page<ProductResponse> all(@RequestParam(defaultValue="0") @Min(0) int page,
            @RequestParam(defaultValue="10") @Min(1) @Max(100) int size, @RequestParam(defaultValue="id") String sortBy,
            @RequestParam(defaultValue="asc") String direction,
            @RequestParam(required=false) String keyword,
            @RequestParam(required=false) String category) {
        if (!List.of("id", "title", "price", "category").contains(sortBy)) throw new IllegalArgumentException("sortBy must be one of: id, title, price, category");
        if (!List.of("asc", "desc").contains(direction.toLowerCase())) throw new IllegalArgumentException("direction must be asc or desc");
        Sort sort="desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return service.findAll(PageRequest.of(page,size,sort), keyword, category);
    }
    @GetMapping("/products/{id}") public ProductResponse byId(@PathVariable @Positive Long id) { return service.findOne(id); }
    @PutMapping("/products/{id}") public ProductResponse update(@PathVariable @Positive Long id, @Valid @RequestBody ProductRequest request) { return service.update(id,request); }
    @DeleteMapping("/products/{id}") public ResponseEntity<Void> delete(@PathVariable @Positive Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
    @GetMapping("/fakestore/products") public List<FakeStoreClient.RemoteProduct> fakeStoreProducts() { return service.fakeStoreAll(); }
    @GetMapping("/fakestore/products/{id}") public FakeStoreClient.RemoteProduct fakeStoreProduct(@PathVariable @Positive Long id) { return service.fakeStoreById(id); }
}
