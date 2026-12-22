package com.shopsphere.payment.exception;

public class OrderServiceException extends RuntimeException {

    public OrderServiceException(String message) {
        super(message);
    }
}