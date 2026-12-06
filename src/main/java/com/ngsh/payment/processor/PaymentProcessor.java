package com.ngsh.payment.processor;

import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;
import com.ngsh.payment.service.PaymentMethod;
import com.ngsh.payment.service.Refundable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class PaymentProcessor {
    private final List<PaymentReceipt> transactionHistory = new ArrayList<>();
    private final Map<String, PaymentReceipt> receiptsById = new HashMap<>();
    private final Set<String> refundedTransactionIds = new HashSet<>();

    public PaymentReceipt process(PaymentMethod method, BigDecimal amount) {
        System.out.println("\n--- Initiating " + method.getMethodName() + " Payment of INR " + amount + " ---");
        try {
            PaymentReceipt receipt = method.pay(amount);
            transactionHistory.add(receipt);
            receiptsById.put(receipt.transactionId(), receipt);
            System.out.println("SUCCESS: " + receipt.message() + " [Txn ID: " + receipt.transactionId() + "]");
            return receipt;
        } catch (PaymentProcessingException e) {
            String failedTxnId = "FAIL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            PaymentReceipt failedReceipt = new PaymentReceipt(
                    failedTxnId, method.getMethodName(), method.getPayerId(), amount, PaymentStatus.FAILED,
                    LocalDateTime.now(), e.getMessage());
            transactionHistory.add(failedReceipt);
            receiptsById.put(failedTxnId, failedReceipt);
            System.out.println("FAILED: " + e.getMessage());
            return failedReceipt;
        } finally {
            System.out.println("--- Transaction attempt closed ---");
        }
    }

    public PaymentReceipt processRefund(PaymentMethod method, String transactionId, BigDecimal amount) {
        if (!(method instanceof Refundable refundable)) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Refund not supported for " + method.getMethodName());
        }

        PaymentReceipt original = receiptsById.get(transactionId);
        if (original == null) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Transaction not found: " + transactionId);
        }
        if (original.status() != PaymentStatus.SUCCESS) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Only successful transactions can be refunded.");
        }
        if (refundedTransactionIds.contains(transactionId)) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Transaction has already been refunded: " + transactionId);
        }
        if (!Objects.equals(original.paymentMethod(), method.getMethodName())
                || !Objects.equals(original.payerId(), method.getPayerId())) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Payment method or payer does not match original transaction.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Refund amount must be greater than zero.");
        }
        if (amount.compareTo(original.amount()) > 0) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount,
                    "Refund amount exceeds original transaction amount of " + original.amount());
        }

        try {
            PaymentReceipt receipt = refundable.refund(transactionId, amount);
            refundedTransactionIds.add(transactionId);
            transactionHistory.add(receipt);
            System.out.println("REFUNDED: " + receipt.message());
            return receipt;
        } catch (PaymentProcessingException e) {
            return rejectRefund(transactionId, method.getMethodName(), method.getPayerId(), amount, e.getMessage());
        }
    }

    private PaymentReceipt rejectRefund(String transactionId, String methodName, String payerId,
                                        BigDecimal amount, String reason) {
        System.out.println("REFUND REJECTED: " + reason);
        return new PaymentReceipt(transactionId, methodName, payerId, amount,
                PaymentStatus.FAILED, LocalDateTime.now(), reason);
    }

    public List<PaymentReceipt> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }
}