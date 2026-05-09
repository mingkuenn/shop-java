package com.example.shop.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.shop.exceptions.InsufficientStockException;
import com.example.shop.exceptions.ResourceNotFound;
import com.example.shop.exceptions.UnauthorizedException;
import com.example.shop.models.Shop;
import com.example.shop.models.User;
import com.example.shop.models.product.Order;
import com.example.shop.models.product.OrderItem;
import com.example.shop.models.product.Product;
import com.example.shop.models.product.ProductStock;
import com.example.shop.repositories.OrderRepository;
import com.example.shop.repositories.ProductRepository;
import com.example.shop.repositories.ProductStockRepository;
import com.example.shop.repositories.ShopRepository;

import jakarta.transaction.Transactional;

@Service
public class ProductService {

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductStockRepository productStockRepository;

    public Product createProduct(Long shopId, User user, int stock, String descripton) throws ResourceNotFound {
        Shop shop = shopRepository.findById(shopId).orElseThrow();

        // Ensures the shop owner is the current user
        if (!shop.getOwner().getUserId().equals(user.getUserId())) {
            throw new UnauthorizedException("User is not shop owner.");
        }

        Product product = Product.builder()
                .shop(shop)
                .description(descripton)
                .build();

        Product savedProduct = productRepository.save(product);

        ProductStock productStock = ProductStock.builder()
                .product(savedProduct)
                .stock(stock)
                .build();

        ProductStock savedProductStock = productStockRepository.save(productStock);

        return product;
    }

    public void removeProduct(Long productId) {
        productRepository.deleteById(productId);
    }

    /**
     * Handles updating quantity of products in ProductQuantity table.
     * Add entries in Order table
     * Transactional
     * 
     * @param itemsToBuy Map{<product_key>: <quantity>}
     */
    @Transactional
    public Order orderProduct(Map<Long, Integer> itemsToBuy, User user) throws RuntimeException {
        var productIds = itemsToBuy.keySet().stream().sorted().toList();

        // We want to lock all relavent entry from here
        List<ProductStock> productStocks = productStockRepository.findAllByProductIdsWithLock(productIds);
        List<OrderItem> orderItems = new ArrayList<>();

        // Build the order first, then add the whole list after all iteration
        Order toOrder = Order.builder().user(user).build();

        for (ProductStock p : productStocks) {
            var productId = p.getProductId();
            var product = p.getProduct();
            var price = product.getPrice();
            var stock = p.getStock();
            var requestQuantity = itemsToBuy.get(productId);

            if (requestQuantity > stock) {
                throw new InsufficientStockException(productId, stock, requestQuantity);
            }

            var updatedStock = stock - requestQuantity;

            // Update Iterators
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(requestQuantity)
                    .unitPriceAtPurchase(price)
                    .order(toOrder)
                    .build();
            orderItems.add(orderItem);

            p.setStock(updatedStock);
        }

        // Update database (No need to saave all for orderItems)
        Order order = orderRepository.save(toOrder);

        return order;
    }
}
