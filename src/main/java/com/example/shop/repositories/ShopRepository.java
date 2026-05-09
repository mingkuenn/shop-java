package com.example.shop.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.shop.models.Shop;

@Repository
public interface ShopRepository extends JpaRepository<Shop, Long> {

}
