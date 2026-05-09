package com.example.shop.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.shop.dto.CreateShopRequest;
import com.example.shop.dto.Shop.ShopDTO;
import com.example.shop.models.Shop;
import com.example.shop.models.User;
import com.example.shop.service.ShopService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/shop")
public class ShopController {
    @Autowired
    private ShopService shopService;

    @GetMapping("/{shopId}")
    public ResponseEntity<ShopDTO> getMethodName(@PathVariable Long shopId, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(shopService.getShopForUser(shopId, user));
    }

    @PostMapping("/create")
    public Shop postMethodName(@RequestBody CreateShopRequest request,
            @AuthenticationPrincipal User user) {

        Shop shop = shopService.createShop(user, request.getShopName());

        return shop;
    }

}
