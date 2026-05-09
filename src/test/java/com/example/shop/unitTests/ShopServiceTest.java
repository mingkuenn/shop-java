package com.example.shop.unitTests;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.shop.dto.Shop.ShopOwnerDTO;
import com.example.shop.dto.Shop.ShopVisitorDTO;
import com.example.shop.models.Shop;
import com.example.shop.models.User;
import com.example.shop.repositories.ShopRepository;
import com.example.shop.service.ShopService;

@ExtendWith(MockitoExtension.class)
public class ShopServiceTest {
    @Mock
    private ShopRepository shopRepository;

    @InjectMocks
    private ShopService shopService;

    @Test
    void getShopForUser_CaseOwner_ReturnsOwnerDTO() {
        User shopOwner = User.builder()
                .userId(2L)
                .username("jeff")
                .password("jeff2005").build();

        Shop shop = Shop.builder()
                .owner(shopOwner)
                .shopId(1L)
                .shopName("jeff's shop").build();

        when(shopRepository.findById(shop.getShopId())).thenReturn(Optional.of(shop));

        var response = shopService.getShopForUser(1L, shopOwner);
        assertTrue(response instanceof ShopOwnerDTO);
    }

    @Test
    void getShopForUser_CaseVisitor_ReturnsVisitorDTO() {
        User shopOwner = User.builder()
                .userId(1L)
                .username("jeff")
                .password("jeff2005").build();

        User currentUser = User.builder()
                .userId(2L)
                .username("alex")
                .password("alex1111").build();

        Shop shop = Shop.builder()
                .owner(shopOwner)
                .shopId(1L)
                .shopName("jeff's shop").build();

        when(shopRepository.findById(shop.getShopId())).thenReturn(Optional.of(shop));

        var response = shopService.getShopForUser(1L, currentUser);
        assertTrue(response instanceof ShopVisitorDTO);
    }
}
