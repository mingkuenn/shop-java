package com.example.shop.integrationTests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.example.shop.exceptions.InsufficientStockException;
import com.example.shop.models.Shop;
import com.example.shop.models.User;
import com.example.shop.models.product.Product;
import com.example.shop.models.product.ProductStock;
import com.example.shop.repositories.ProductRepository;
import com.example.shop.repositories.ProductStockRepository;
import com.example.shop.service.ProductService;

@DataJpaTest
@Import(ProductService.class)
public class ProductServiceTest {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ProductService productService;
    @Autowired
    private ProductStockRepository productStockRepository;

    private User visitor;
    private Product product1;
    private Product product2;
    private ProductStock productStock1;
    private ProductStock productStock2;

    @BeforeEach
    void globalSetup(@Autowired TestEntityManager entityManager) {
        // Add Each layer of database step by step
        User visitor = User.builder()
                .username("john")
                .password("john1234").build();

        this.visitor = entityManager.persistAndFlush(visitor);

        User shopOwner = User.builder()
                .username("jeff")
                .password("jeff2005").build();

        Shop shop = Shop.builder()
                .owner(shopOwner)
                .shopName("jeff's shop").build();

        shopOwner = entityManager.persistAndFlush(shopOwner);
        shop = entityManager.persistAndFlush(shop);

        Product product1 = Product.builder()
                .shop(shop)
                .name("product1")
                .price(BigDecimal.valueOf(10))
                .build();

        Product product2 = Product.builder()
                .name("product2")
                .shop(shop)
                .price(BigDecimal.valueOf(10))
                .build();

        this.product1 = entityManager.persistAndFlush(product1);
        this.product2 = entityManager.persistAndFlush(product2);

        ProductStock productStock1 = ProductStock.builder()
                .product(product1)
                .stock(10)
                .build();

        ProductStock productStock2 = ProductStock.builder()
                .product(product2)
                .stock(10)
                .build();

        this.productStock1 = entityManager.persistAndFlush(productStock1);
        this.productStock2 = entityManager.persistAndFlush(productStock2);
    }

    @Test
    void orderProduct_CaseInsufficientStock_Rollback(@Autowired TestEntityManager entityManager) {
        Map<Long, Integer> orderRequest = new HashMap<>();
        orderRequest.put(product1.getProductId(), 5);
        orderRequest.put(product2.getProductId(), 30);

        // Check if it throws the correct error
        assertThrows(InsufficientStockException.class, () -> {
            productService.orderProduct(orderRequest, this.visitor);
        });

        // flush transactional rollback to h2
        entityManager.clear();

        // Check if the transaction is rollbacked
        ProductStock productStock = productStockRepository.findById(product1.getProductId()).orElseThrow();
        assertEquals(10, productStock.getStock());
    }

    // 2. If simutaneous request to same product, only one passes

    // 3. If placed order, but product removed by shop owner after so
    // Product is still retrievable

    // 4. If order 15 min idle without payment, cancel order

    // 5. Periodiclly remove cancelled order
}
