package com.example.shop.exceptions;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String comment) {
        super(comment);
    }
}
