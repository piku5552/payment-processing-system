package com.ngsh.payment.exception;

public class InsufficientFundsException extends PaymentProcessingException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}