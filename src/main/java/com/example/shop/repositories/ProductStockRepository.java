package com.example.shop.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.shop.models.product.ProductStock;

import jakarta.persistence.LockModeType;

@Repository
public interface ProductStockRepository extends JpaRepository<ProductStock, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select p from ProductStock p where p.productId in :productIds order by p.id asc")
    public List<ProductStock> findAllByProductIdsWithLock(List<Long> productIds);
}
