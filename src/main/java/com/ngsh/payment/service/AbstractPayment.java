package com.ngsh.payment.service;

import com.ngsh.payment.exception.InvalidPaymentDetailsException;
import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public abstract class AbstractPayment implements PaymentMethod {

    protected void validateAmount(BigDecimal amount) throws InvalidPaymentDetailsException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentDetailsException("Payment amount must be greater than zero.");
        }
    }

    protected String generateTransactionId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    protected PaymentReceipt createReceipt(String txnId, BigDecimal amount, PaymentStatus status, String message) {
        return new PaymentReceipt(txnId, getMethodName(), getPayerId(), amount, status, LocalDateTime.now(), message);
    }

    @Override
    public final PaymentReceipt pay(BigDecimal amount) throws PaymentProcessingException {
        validateAmount(amount);
        validateDetails();
        return executePayment(amount);
    }

    protected abstract PaymentReceipt executePayment(BigDecimal amount) throws PaymentProcessingException;
}