package com.ngsh.payment.impl;

import com.ngsh.payment.exception.InsufficientFundsException;
import com.ngsh.payment.exception.InvalidPaymentDetailsException;
import com.ngsh.payment.exception.PaymentProcessingException;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;
import com.ngsh.payment.service.AbstractPayment;

import java.math.BigDecimal;

public class CashPayment extends AbstractPayment {
    private final BigDecimal cashTendered;

    public CashPayment(BigDecimal cashTendered) {
        this.cashTendered = cashTendered;
    }

    @Override
    public void validateDetails() throws PaymentProcessingException {
        if (cashTendered == null || cashTendered.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentDetailsException("Cash tendered must be greater than zero.");
        }
    }

    @Override
    protected PaymentReceipt executePayment(BigDecimal amount) throws PaymentProcessingException {
        if (cashTendered.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient cash. Required: " + amount + ", Tendered: " + cashTendered);
        }
        BigDecimal change = cashTendered.subtract(amount);
        String txnId = generateTransactionId("CASH");
        return createReceipt(txnId, amount, PaymentStatus.SUCCESS,
                "Cash payment successful. Change returned: " + change);
    }

    @Override
    public String getMethodName() {
        return "CASH";
    }
}