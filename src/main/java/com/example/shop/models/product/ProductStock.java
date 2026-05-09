package com.example.shop.models.product;

import java.util.UUID;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Table(name = "product_stock", check = @CheckConstraint(name = "positive_stock_check", constraint = "stock >= 0"))
@Builder
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductStock {
    @Id
    private Long productId;

    // We want ot do transactional stock management
    // So we seperate out a new table with 1 to 1 mapping
    // Parent: Product
    @OneToOne
    @MapsId
    @JoinColumn(name = "product_id")
    private Product product;

    @Column
    private int stock;
}
