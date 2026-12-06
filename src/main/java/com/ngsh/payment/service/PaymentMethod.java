package com.ngsh.payment.service;

import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import java.math.BigDecimal;

public interface PaymentMethod {
    void validateDetails() throws PaymentProcessingException;
    PaymentReceipt pay(BigDecimal amount) throws PaymentProcessingException;
    String getMethodName();
    default String getPayerId() {
        return getMethodName();
    }
}