package com.ngsh.payment.impl;

import com.ngsh.payment.exception.InsufficientFundsException;
import com.ngsh.payment.exception.InvalidPaymentDetailsException;
import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;
import com.ngsh.payment.service.AbstractPayment;
import com.ngsh.payment.service.Refundable;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CardPayment extends AbstractPayment implements Refundable {
    private static final DateTimeFormatter EXPIRY_FORMATTER = DateTimeFormatter.ofPattern("MM/yy");

    private final String cardNumber;
    private final String cvv;
    private final String expiry; // MM/YY
    private BigDecimal availableBalance;

    public CardPayment(String cardNumber, String cvv, String expiry, BigDecimal availableBalance) {
        this.cardNumber = cardNumber;
        this.cvv = cvv;
        this.expiry = expiry;
        this.availableBalance = availableBalance;
    }

    @Override
    public void validateDetails() throws PaymentProcessingException {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new InvalidPaymentDetailsException("Card number must be exactly 16 digits.");
        }
        if (cvv == null || !cvv.matches("\\d{3}")) {
            throw new InvalidPaymentDetailsException("CVV must be 3 digits.");
        }
        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new InvalidPaymentDetailsException("Expiry must be in MM/YY format.");
        }
        YearMonth expiryMonth = YearMonth.parse(expiry, EXPIRY_FORMATTER);
        if (expiryMonth.isBefore(YearMonth.now())) {
            throw new InvalidPaymentDetailsException("Card has expired.");
        }
    }

    @Override
    protected PaymentReceipt executePayment(BigDecimal amount) throws PaymentProcessingException {
        if (availableBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient card balance.");
        }
        availableBalance = availableBalance.subtract(amount);
        String txnId = generateTransactionId("CARD");
        return createReceipt(txnId, amount, PaymentStatus.SUCCESS,
                "Card ending with " + cardNumber.substring(12) + " charged successfully.");
    }

    @Override
    public PaymentReceipt refund(String transactionId, BigDecimal amount) throws PaymentProcessingException {
        validateAmount(amount);
        availableBalance = availableBalance.add(amount);
        return createReceipt(transactionId, amount, PaymentStatus.REFUNDED,
                "Refunded to card ending with " + cardNumber.substring(12));
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    @Override
    public String getMethodName() {
        return "CARD";
    }

    @Override
    public String getPayerId() {
        if (cardNumber == null || cardNumber.length() < 8) {
            return "CARD-INVALID";
        }
        return "CARD-" + cardNumber.substring(0, 4) + "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}