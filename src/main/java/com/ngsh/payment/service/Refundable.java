package com.ngsh.payment.service;

import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import java.math.BigDecimal;

public interface Refundable {
    PaymentReceipt refund(String transactionId, BigDecimal amount) throws PaymentProcessingException;
}