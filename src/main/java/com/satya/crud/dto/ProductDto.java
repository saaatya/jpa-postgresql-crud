package com.satya.crud.dto;

import com.satya.crud.entity.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDto {

    public record CreateProductRequest(
            @NotBlank String sku,
            @NotBlank String name,
            String description,
            @NotBlank String category,
            @NotNull @Positive BigDecimal price,
            @PositiveOrZero int stockQuantity
    ) {}

    public record UpdateProductRequest(
            String name,
            String description,
            String category,
            BigDecimal price,
            Integer stockQuantity,
            Product.ProductStatus status
    ) {}

    public record ProductResponse(
            Long id,
            String sku,
            String name,
            String description,
            String category,
            BigDecimal price,
            int stockQuantity,
            Product.ProductStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static ProductResponse from(Product p) {
            return new ProductResponse(
                    p.getId(), p.getSku(), p.getName(), p.getDescription(),
                    p.getCategory(), p.getPrice(), p.getStockQuantity(),
                    p.getStatus(), p.getCreatedAt(), p.getUpdatedAt()
            );
        }
    }

    public record PagedResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}

    public record CategoryStats(
            String category,
            long productCount,
            BigDecimal averagePrice
    ) {}
}
