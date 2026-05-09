package com.example.shop.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.shop.dto.Shop.ShopDTO;
import com.example.shop.dto.Shop.ShopOwnerDTO;
import com.example.shop.dto.Shop.ShopVisitorDTO;
import com.example.shop.exceptions.ResourceNotFound;
import com.example.shop.models.Shop;
import com.example.shop.models.User;
import com.example.shop.models.product.Product;
import com.example.shop.repositories.ProductRepository;
import com.example.shop.repositories.ShopRepository;

@Service
public class ShopService {

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private ProductRepository productRepository;

    public ShopDTO getShopForUser(Long shopId, User currentUser) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFound("ShopId", shopId.toString()));

        // We want to seperate the response for owner and visitor
        if (currentUser != null && shop.getOwner().getUserId().equals(currentUser.getUserId())) {
            return convertToOwnerDTO(shop);
        }

        return convertToVisitorDTO(shop);
    }

    public Shop createShop(User user, String shopName) {
        Shop toInsert = Shop.builder().owner(user).shopName(shopName).build();
        Shop shop = shopRepository.save(toInsert);
        return shop;
    }

    public Product setPaymentAccount(Long productId, String paymentId) {
        Product product = productRepository.getReferenceById(productId);
        if (product == null) {
            throw new ResourceNotFound("productId", productId.toString());
        }

        product.setPaymentId(paymentId);
        productRepository.save(product);
        return product;
    }

    private ShopOwnerDTO convertToOwnerDTO(Shop shop) {
        return new ShopOwnerDTO(shop.getShopId(), shop.getShopName(), shop.getFavicon(), shop.getDesciption(),
                shop.getTotalSold());
    }

    private ShopVisitorDTO convertToVisitorDTO(Shop shop) {
        return new ShopVisitorDTO(shop.getShopId(), shop.getShopName(), shop.getFavicon(), shop.getDesciption());
    }

}
