package com.example.shop.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.shop.models.product.Product;
import com.example.shop.repositories.ProductRepository;

@Service
public class BrowseService {
    @Autowired
    private ProductRepository productRepository;

    public Page<Product> getSuggestedProducts(PageRequest pageRequest) {
        Page<Product> products = productRepository.findAll(pageRequest);
        return products;
    }
}
