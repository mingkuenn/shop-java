package com.example.shop.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.ManyToAny;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "Products", check = {
        @CheckConstraint(name = "positive_stock_check", constraint = "stock >= 0"),
        @CheckConstraint(name = "positive_price_check", constraint = "price > 0")
})
@Data
public class Product {
    @Id
    @GeneratedValue
    @Column(columnDefinition = "UUID")
    private UUID productUuid;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "image_url")
    @JdbcTypeCode(SqlTypes.ARRAY)
    private List<String> imageUrls;

    @Column
    private int stock;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}