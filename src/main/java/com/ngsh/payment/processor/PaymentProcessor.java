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
import java.util.List;

public class PaymentProcessor {
    private final List<PaymentReceipt> transactionHistory = new ArrayList<>();

    public PaymentReceipt process(PaymentMethod method, BigDecimal amount) {
        System.out.println("\n--- Initiating " + method.getMethodName() + " Payment of INR " + amount + " ---");
        try {
            PaymentReceipt receipt = method.pay(amount);
            transactionHistory.add(receipt);
            System.out.println("SUCCESS: " + receipt.message() + " [Txn ID: " + receipt.transactionId() + "]");
            return receipt;
        } catch (PaymentProcessingException e) {
            PaymentReceipt failedReceipt = new PaymentReceipt(
                    "FAILED", method.getMethodName(), amount, PaymentStatus.FAILED,
                    LocalDateTime.now(), e.getMessage());
            transactionHistory.add(failedReceipt);
            System.out.println("FAILED: " + e.getMessage());
            return failedReceipt;
        } finally {
            System.out.println("--- Transaction attempt closed ---");
        }
    }

    public PaymentReceipt processRefund(PaymentMethod method, String transactionId, BigDecimal amount) {
        if (!(method instanceof Refundable refundable)) {
            System.out.println("REFUND REJECTED: " + method.getMethodName() + " does not support refunds.");
            return new PaymentReceipt(transactionId, method.getMethodName(), amount,
                    PaymentStatus.FAILED, LocalDateTime.now(), "Refund not supported for " + method.getMethodName());
        }
        try {
            PaymentReceipt receipt = refundable.refund(transactionId, amount);
            transactionHistory.add(receipt);
            System.out.println("REFUNDED: " + receipt.message());
            return receipt;
        } catch (PaymentProcessingException e) {
            System.out.println("REFUND FAILED: " + e.getMessage());
            return new PaymentReceipt(transactionId, method.getMethodName(), amount,
                    PaymentStatus.FAILED, LocalDateTime.now(), e.getMessage());
        }
    }

    public List<PaymentReceipt> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }
}