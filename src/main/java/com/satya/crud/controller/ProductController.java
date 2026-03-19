package com.satya.crud.controller;

import com.satya.crud.dto.ProductDto;
import com.satya.crud.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductDto.ProductResponse> createProduct(
            @Valid @RequestBody ProductDto.CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request));
    }

    @GetMapping("/{sku}")
    public ResponseEntity<ProductDto.ProductResponse> getProduct(@PathVariable String sku) {
        return ResponseEntity.ok(productService.getProductBySku(sku));
    }

    @GetMapping
    public ResponseEntity<ProductDto.PagedResponse<ProductDto.ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return ResponseEntity.ok(productService.getAllProducts(
                PageRequest.of(page, size, Sort.by(sortBy).descending())));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ProductDto.PagedResponse<ProductDto.ProductResponse>> getByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getByCategory(
                category, PageRequest.of(page, size, Sort.by("price").ascending())));
    }

    @GetMapping("/search")
    public ResponseEntity<ProductDto.PagedResponse<ProductDto.ProductResponse>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.search(
                keyword, PageRequest.of(page, size)));
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<ProductDto.ProductResponse>> getByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        return ResponseEntity.ok(productService.getByPriceRange(min, max));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductDto.ProductResponse>> getLowStock(
            @RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(productService.getLowStockProducts(threshold));
    }

    @GetMapping("/stats/categories")
    public ResponseEntity<List<ProductDto.CategoryStats>> getCategoryStats() {
        return ResponseEntity.ok(productService.getCategoryStats());
    }

    @PatchMapping("/{sku}")
    public ResponseEntity<ProductDto.ProductResponse> updateProduct(
            @PathVariable String sku,
            @RequestBody ProductDto.UpdateProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(sku, request));
    }

    @DeleteMapping("/{sku}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String sku) {
        productService.deleteProduct(sku);
        return ResponseEntity.noContent().build();
    }
}
