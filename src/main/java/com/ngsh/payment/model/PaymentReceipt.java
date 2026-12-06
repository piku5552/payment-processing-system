package com.ngsh.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentReceipt(
        String transactionId,
        String paymentMethod,
        String payerId,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime timestamp,
        String message
) {
    public PaymentReceipt(String transactionId, String paymentMethod, BigDecimal amount,
                          PaymentStatus status, LocalDateTime timestamp, String message) {
        this(transactionId, paymentMethod, paymentMethod, amount, status, timestamp, message);
    }
}