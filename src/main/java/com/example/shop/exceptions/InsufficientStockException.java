package com.example.shop.exceptions;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(
            Long productId, int existingStockCount, int requestQuantity) {
        super(String.format(
                "Insufficient stock for product %s: Existing %d, Request %d.",
                productId.toString(), existingStockCount, requestQuantity));
    }
}
