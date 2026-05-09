package com.example.shop.exceptions;

public class ResourceNotFound extends RuntimeException {
    public ResourceNotFound(String resourceName, String message) {
        super(resourceName + ": " + message);
    }
}
