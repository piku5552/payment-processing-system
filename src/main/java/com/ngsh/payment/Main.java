package com.ngsh.payment;

import com.ngsh.payment.impl.CardPayment;
import com.ngsh.payment.impl.CashPayment;
import com.ngsh.payment.impl.OnlinePayment;
import com.ngsh.payment.impl.UpiPayment;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.processor.PaymentProcessor;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentProcessor();

        // 1. Valid Cash Payment
        CashPayment cash = new CashPayment(new BigDecimal("1000"));
        processor.process(cash, new BigDecimal("750"));

        // 2. Valid Card Payment + Refund
        CardPayment card = new CardPayment("4111111111111234", "123", "12/28", new BigDecimal("5000"));
        PaymentReceipt cardReceipt = processor.process(card, new BigDecimal("1500"));
        processor.processRefund(card, cardReceipt.transactionId(), new BigDecimal("500"));

        // 3. Valid UPI Payment
        UpiPayment upi = new UpiPayment("biswajit@okaxis", new BigDecimal("10000"));
        processor.process(upi, new BigDecimal("2500"));

        // 4. Valid Online Payment
        OnlinePayment online = new OnlinePayment("SBI", "123456789012", "456789", new BigDecimal("20000"));
        processor.process(online, new BigDecimal("4000"));

        // 5. Invalid Cases (Exception Handling Demo)
        CardPayment invalidCard = new CardPayment("12345", "12", "99/99", new BigDecimal("500"));
        processor.process(invalidCard, new BigDecimal("100"));

        UpiPayment lowBalanceUpi = new UpiPayment("user@upi", new BigDecimal("100"));
        processor.process(lowBalanceUpi, new BigDecimal("500"));

        // 6. Cash Refund Rejection Demo
        processor.processRefund(cash, "CASH-001", new BigDecimal("100"));

        System.out.println("\n=== Total Transactions Logged: " + processor.getTransactionHistory().size() + " ===");
    }
}