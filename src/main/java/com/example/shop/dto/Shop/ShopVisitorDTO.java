package com.example.shop.dto.Shop;

import java.net.URI;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ShopVisitorDTO implements ShopDTO {
    private Long shopId;
    private String shopName;
    private URI favicon;
    private String desciption;
}
