package com.ngsh.payment.impl;

import com.ngsh.payment.exception.InsufficientFundsException;
import com.ngsh.payment.exception.InvalidPaymentDetailsException;
import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;
import com.ngsh.payment.service.AbstractPayment;
import com.ngsh.payment.service.Refundable;

import java.math.BigDecimal;

public class UpiPayment extends AbstractPayment implements Refundable {
    private static final BigDecimal UPI_LIMIT = new BigDecimal("100000");
    private final String upiId;
    private BigDecimal accountBalance;

    public UpiPayment(String upiId, BigDecimal accountBalance) {
        this.upiId = upiId;
        this.accountBalance = accountBalance;
    }

    @Override
    public void validateDetails() throws PaymentProcessingException {
        if (upiId == null || !upiId.matches("^[\\w.-]+@[\\w.-]+$")) {
            throw new InvalidPaymentDetailsException("Invalid UPI ID format (expected: name@bank).");
        }
    }

    @Override
    protected PaymentReceipt executePayment(BigDecimal amount) throws PaymentProcessingException {
        if (amount.compareTo(UPI_LIMIT) > 0) {
            throw new InvalidPaymentDetailsException("UPI transaction exceeds single-transfer limit of 1,00,000.");
        }
        if (accountBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient balance in UPI-linked bank account.");
        }
        accountBalance = accountBalance.subtract(amount);
        String txnId = generateTransactionId("UPI");
        return createReceipt(txnId, amount, PaymentStatus.SUCCESS,
                "UPI payment completed via " + upiId);
    }

    @Override
    public PaymentReceipt refund(String transactionId, BigDecimal amount) throws PaymentProcessingException {
        validateAmount(amount);
        accountBalance = accountBalance.add(amount);
        return createReceipt(transactionId, amount, PaymentStatus.REFUNDED,
                "UPI refund credited to " + upiId);
    }

    public BigDecimal getAccountBalance() {
        return accountBalance;
    }

    @Override
    public String getMethodName() {
        return "UPI";
    }

    @Override
    public String getPayerId() {
        return (upiId == null || upiId.isBlank()) ? "UPI-INVALID" : "UPI-" + upiId;
    }
}
