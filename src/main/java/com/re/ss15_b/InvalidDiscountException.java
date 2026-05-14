package com.re.ss15_b;

public class InvalidDiscountException
        extends RuntimeException {

    public InvalidDiscountException(String message) {
        super(message);
    }
}