package com.ngsh.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentReceipt(
        String transactionId,
        String paymentMethod,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime timestamp,
        String message
) {}