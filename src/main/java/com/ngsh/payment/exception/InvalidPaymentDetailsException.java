package com.ngsh.payment.exception;

public class InvalidPaymentDetailsException extends PaymentProcessingException {
    public InvalidPaymentDetailsException(String message) {
        super(message);
    }
}