package com.satya.crud.repository;

import com.satya.crud.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("ProductRepository Integration Tests with Testcontainers")
class ProductRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();

        Product p1 = new Product();
        p1.setSku("SKU-001"); p1.setName("Air Max 90"); p1.setCategory("Footwear");
        p1.setPrice(new BigDecimal("120.00")); p1.setStockQuantity(50);

        Product p2 = new Product();
        p2.setSku("SKU-002"); p2.setName("Dri-FIT Shirt"); p2.setCategory("Apparel");
        p2.setPrice(new BigDecimal("35.00")); p2.setStockQuantity(5);

        Product p3 = new Product();
        p3.setSku("SKU-003"); p3.setName("Air Force 1"); p3.setCategory("Footwear");
        p3.setPrice(new BigDecimal("90.00")); p3.setStockQuantity(100);

        productRepository.saveAll(List.of(p1, p2, p3));
    }

    @Test
    @DisplayName("Should find product by SKU")
    void findBySku_ExistingSku_ReturnsProduct() {
        Optional<Product> result = productRepository.findBySku("SKU-001");
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Air Max 90");
    }

    @Test
    @DisplayName("Should return empty for non-existent SKU")
    void findBySku_NonExistentSku_ReturnsEmpty() {
        Optional<Product> result = productRepository.findBySku("INVALID");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should find products by category with pagination")
    void findByCategory_Footwear_ReturnsTwoProducts() {
        Page<Product> page = productRepository.findByCategory("Footwear", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).allMatch(p -> p.getCategory().equals("Footwear"));
    }

    @Test
    @DisplayName("Should find products within price range")
    void findByPriceRange_ValidRange_ReturnsMatchingProducts() {
        List<Product> results = productRepository.findByPriceRange(
                new BigDecimal("50.00"), new BigDecimal("150.00"));
        assertThat(results).hasSize(2);
        assertThat(results).allMatch(p ->
                p.getPrice().compareTo(new BigDecimal("50.00")) >= 0 &&
                p.getPrice().compareTo(new BigDecimal("150.00")) <= 0);
    }

    @Test
    @DisplayName("Should find low stock products below threshold")
    void findLowStockProducts_ThresholdTen_ReturnsLowStockItems() {
        List<Product> lowStock = productRepository.findLowStockProducts(10);
        assertThat(lowStock).hasSize(1);
        assertThat(lowStock.get(0).getSku()).isEqualTo("SKU-002");
    }

    @Test
    @DisplayName("Should search products by keyword in name or category")
    void searchByKeyword_Air_ReturnsMatchingProducts() {
        Page<Product> results = productRepository.searchByKeyword("Air", PageRequest.of(0, 10));
        assertThat(results.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return category stats with count and average price")
    void getCategoryStats_ReturnsStatsForAllCategories() {
        List<Object[]> stats = productRepository.getCategoryStats();
        assertThat(stats).isNotEmpty();
        assertThat(stats).hasSizeGreaterThanOrEqualTo(2);
    }
}
