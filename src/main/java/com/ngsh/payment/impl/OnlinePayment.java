package com.ngsh.payment.impl;

import com.ngsh.payment.exception.InsufficientFundsException;
import com.ngsh.payment.exception.InvalidPaymentDetailsException;
import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;
import com.ngsh.payment.service.AbstractPayment;
import com.ngsh.payment.service.Refundable;

import java.math.BigDecimal;

public class OnlinePayment extends AbstractPayment implements Refundable {
    private final String bankName;
    private final String accountNumber;
    private final String otp;
    private BigDecimal accountBalance;

    public OnlinePayment(String bankName, String accountNumber, String otp, BigDecimal accountBalance) {
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.otp = otp;
        this.accountBalance = accountBalance;
    }

    @Override
    public void validateDetails() throws PaymentProcessingException {
        if (bankName == null || bankName.isBlank()) {
            throw new InvalidPaymentDetailsException("Bank name cannot be empty.");
        }
        if (accountNumber == null || !accountNumber.matches("\\d{9,18}")) {
            throw new InvalidPaymentDetailsException("Account number must be between 9 and 18 digits.");
        }
        if (otp == null || !otp.matches("\\d{6}")) {
            throw new InvalidPaymentDetailsException("Invalid OTP. Must be 6 digits.");
        }
    }

    @Override
    protected PaymentReceipt executePayment(BigDecimal amount) throws PaymentProcessingException {
        if (accountBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in " + bankName + " account.");
        }
        accountBalance = accountBalance.subtract(amount);
        String txnId = generateTransactionId("NET");
        return createReceipt(txnId, amount, PaymentStatus.SUCCESS,
                "Online NetBanking payment successful via " + bankName);
    }

    @Override
    public PaymentReceipt refund(String transactionId, BigDecimal amount) throws PaymentProcessingException {
        validateAmount(amount);
        accountBalance = accountBalance.add(amount);
        return createReceipt(transactionId, amount, PaymentStatus.REFUNDED,
                "Online payment refunded to " + bankName + " account.");
    }

    public BigDecimal getAccountBalance() {
        return accountBalance;
    }

    @Override
    public String getMethodName() {
        return "ONLINE_BANKING";
    }

    @Override
    public String getPayerId() {
        if (accountNumber == null || accountNumber.length() < 4) {
            return "ONLINE-INVALID";
        }
        return "NET-" + bankName + "-****" + accountNumber.substring(accountNumber.length() - 4);
    }
}