package com.satya.crud.service;

import com.satya.crud.dto.ProductDto;
import com.satya.crud.entity.Product;
import com.satya.crud.exception.DuplicateSkuException;
import com.satya.crud.exception.ProductNotFoundException;
import com.satya.crud.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductDto.ProductResponse createProduct(ProductDto.CreateProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateSkuException("SKU already exists: " + request.sku());
        }
        Product product = new Product();
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        return ProductDto.ProductResponse.from(productRepository.save(product));
    }

    public ProductDto.ProductResponse getProductBySku(String sku) {
        return productRepository.findBySku(sku)
                .map(ProductDto.ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + sku));
    }

    public ProductDto.PagedResponse<ProductDto.ProductResponse> getAllProducts(Pageable pageable) {
        Page<ProductDto.ProductResponse> page = productRepository.findAll(pageable)
                .map(ProductDto.ProductResponse::from);
        return toPagedResponse(page);
    }

    public ProductDto.PagedResponse<ProductDto.ProductResponse> getByCategory(
            String category, Pageable pageable) {
        Page<ProductDto.ProductResponse> page = productRepository
                .findByCategory(category, pageable)
                .map(ProductDto.ProductResponse::from);
        return toPagedResponse(page);
    }

    public ProductDto.PagedResponse<ProductDto.ProductResponse> search(
            String keyword, Pageable pageable) {
        Page<ProductDto.ProductResponse> page = productRepository
                .searchByKeyword(keyword, pageable)
                .map(ProductDto.ProductResponse::from);
        return toPagedResponse(page);
    }

    public List<ProductDto.ProductResponse> getByPriceRange(BigDecimal min, BigDecimal max) {
        return productRepository.findByPriceRange(min, max).stream()
                .map(ProductDto.ProductResponse::from)
                .toList();
    }

    public List<ProductDto.ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold).stream()
                .map(ProductDto.ProductResponse::from)
                .toList();
    }

    public List<ProductDto.CategoryStats> getCategoryStats() {
        return productRepository.getCategoryStats().stream()
                .map(row -> new ProductDto.CategoryStats(
                        (String) row[0],
                        (Long) row[1],
                        BigDecimal.valueOf((Double) row[2]).setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();
    }

    @Transactional
    public ProductDto.ProductResponse updateProduct(String sku, ProductDto.UpdateProductRequest request) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + sku));

        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.category() != null) product.setCategory(request.category());
        if (request.price() != null) product.setPrice(request.price());
        if (request.stockQuantity() != null) product.setStockQuantity(request.stockQuantity());
        if (request.status() != null) product.setStatus(request.status());

        return ProductDto.ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + sku));
        productRepository.delete(product);
    }

    private <T> ProductDto.PagedResponse<T> toPagedResponse(Page<T> page) {
        return new ProductDto.PagedResponse<>(
                page.getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
