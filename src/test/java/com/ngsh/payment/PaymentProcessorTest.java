package com.ngsh.payment;

import com.ngsh.payment.exception.InsufficientFundsException;
import com.ngsh.payment.exception.InvalidPaymentDetailsException;
import com.ngsh.payment.impl.CardPayment;
import com.ngsh.payment.impl.CashPayment;
import com.ngsh.payment.impl.OnlinePayment;
import com.ngsh.payment.impl.UpiPayment;
import com.ngsh.payment.model.PaymentReceipt;
import com.ngsh.payment.model.PaymentStatus;
import com.ngsh.payment.processor.PaymentProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class PaymentProcessorTest {

    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter.ofPattern("MM/yy");
    private static final String FUTURE_EXPIRY = YearMonth.now().plusYears(2).format(EXPIRY_FORMAT);
    private static final String PAST_EXPIRY = YearMonth.now().minusMonths(1).format(EXPIRY_FORMAT);

    private PaymentProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new PaymentProcessor();
    }

    @Test
    void testValidCashPayment() {
        CashPayment cash = new CashPayment(new BigDecimal("1000"));
        PaymentReceipt receipt = processor.process(cash, new BigDecimal("750"));

        assertEquals(PaymentStatus.SUCCESS, receipt.status());
        assertTrue(receipt.message().contains("250"));
    }

    @Test
    void testCashPaymentInsufficientFundsThrowsException() {
        CashPayment cash = new CashPayment(new BigDecimal("200"));
        assertThrows(InsufficientFundsException.class, () -> cash.pay(new BigDecimal("500")));
    }

    @Test
    void testValidCardPaymentAndRefund() {
        CardPayment card = new CardPayment("4111111111111234", "123", FUTURE_EXPIRY, new BigDecimal("5000"));
        PaymentReceipt receipt = processor.process(card, new BigDecimal("1500"));

        assertEquals(PaymentStatus.SUCCESS, receipt.status());
        assertEquals(new BigDecimal("3500"), card.getAvailableBalance());

        PaymentReceipt refundReceipt = processor.processRefund(card, receipt.transactionId(), new BigDecimal("500"));
        assertEquals(PaymentStatus.REFUNDED, refundReceipt.status());
        assertEquals(new BigDecimal("4000"), card.getAvailableBalance());
    }

    @Test
    void testRefundFailsForDifferentCard() {
        CardPayment cardA = new CardPayment("4111111111111234", "123", FUTURE_EXPIRY, new BigDecimal("5000"));
        CardPayment cardB = new CardPayment("5222222222225678", "456", FUTURE_EXPIRY, new BigDecimal("5000"));

        PaymentReceipt receipt = processor.process(cardA, new BigDecimal("1500"));
        assertEquals(PaymentStatus.SUCCESS, receipt.status());

        PaymentReceipt refundReceipt = processor.processRefund(cardB, receipt.transactionId(), new BigDecimal("500"));
        assertEquals(PaymentStatus.FAILED, refundReceipt.status());
        assertEquals(new BigDecimal("3500"), cardA.getAvailableBalance());
        assertEquals(new BigDecimal("5000"), cardB.getAvailableBalance());
    }

    @Test
    void testRefundFailsForUnknownTransactionId() {
        CardPayment card = new CardPayment("4111111111111234", "123", FUTURE_EXPIRY, new BigDecimal("5000"));
        PaymentReceipt refundReceipt = processor.processRefund(card, "CARD-UNKNOWN1", new BigDecimal("500"));

        assertEquals(PaymentStatus.FAILED, refundReceipt.status());
        assertEquals(new BigDecimal("5000"), card.getAvailableBalance());
    }

    @Test
    void testRefundFailsForFailedTransaction() {
        CardPayment card = new CardPayment("4111111111111234", "123", FUTURE_EXPIRY, new BigDecimal("1000"));
        PaymentReceipt failedPayment = processor.process(card, new BigDecimal("5000"));

        assertEquals(PaymentStatus.FAILED, failedPayment.status());

        PaymentReceipt refundReceipt = processor.processRefund(card, failedPayment.transactionId(), new BigDecimal("500"));
        assertEquals(PaymentStatus.FAILED, refundReceipt.status());
        assertEquals(new BigDecimal("1000"), card.getAvailableBalance());
    }

    @Test
    void testRefundFailsWhenAmountExceedsOriginal() {
        CardPayment card = new CardPayment("4111111111111234", "123", FUTURE_EXPIRY, new BigDecimal("5000"));
        PaymentReceipt receipt = processor.process(card, new BigDecimal("1000"));

        PaymentReceipt refundReceipt = processor.processRefund(card, receipt.transactionId(), new BigDecimal("1500"));
        assertEquals(PaymentStatus.FAILED, refundReceipt.status());
        assertEquals(new BigDecimal("4000"), card.getAvailableBalance());
    }

    @Test
    void testDuplicateRefundIsRejected() {
        CardPayment card = new CardPayment("4111111111111234", "123", FUTURE_EXPIRY, new BigDecimal("5000"));
        PaymentReceipt receipt = processor.process(card, new BigDecimal("1500"));

        PaymentReceipt firstRefund = processor.processRefund(card, receipt.transactionId(), new BigDecimal("500"));
        assertEquals(PaymentStatus.REFUNDED, firstRefund.status());

        PaymentReceipt secondRefund = processor.processRefund(card, receipt.transactionId(), new BigDecimal("500"));
        assertEquals(PaymentStatus.FAILED, secondRefund.status());
        assertEquals(new BigDecimal("4000"), card.getAvailableBalance());
    }

    @Test
    void testInvalidCardDetailsThrowsException() {
        CardPayment invalidCard = new CardPayment("12345", "12", "99/99", new BigDecimal("1000"));
        assertThrows(InvalidPaymentDetailsException.class, () -> invalidCard.pay(new BigDecimal("100")));
    }

    @Test
    void testExpiredCardThrowsException() {
        CardPayment expiredCard = new CardPayment("4111111111111234", "123", PAST_EXPIRY, new BigDecimal("5000"));
        assertThrows(InvalidPaymentDetailsException.class, () -> expiredCard.pay(new BigDecimal("500")));
    }

    @Test
    void testUpiLimitExceededThrowsException() {
        UpiPayment upi = new UpiPayment("biswajit@okaxis", new BigDecimal("200000"));
        assertThrows(InvalidPaymentDetailsException.class, () -> upi.pay(new BigDecimal("150000")));
    }

    @Test
    void testValidOnlinePayment() {
        OnlinePayment online = new OnlinePayment("SBI", "123456789012", "456789", new BigDecimal("20000"));
        PaymentReceipt receipt = processor.process(online, new BigDecimal("4000"));

        assertEquals(PaymentStatus.SUCCESS, receipt.status());
        assertEquals(new BigDecimal("16000"), online.getAccountBalance());
    }

    @Test
    void testCashRefundIsRejected() {
        CashPayment cash = new CashPayment(new BigDecimal("500"));
        PaymentReceipt refundReceipt = processor.processRefund(cash, "CASH-001", new BigDecimal("100"));

        assertEquals(PaymentStatus.FAILED, refundReceipt.status());
        assertTrue(refundReceipt.message().contains("Refund not supported"));
    }

    @Test
    void testNegativeAmountThrowsException() {
        UpiPayment upi = new UpiPayment("biswajit@okaxis", new BigDecimal("5000"));
        assertThrows(InvalidPaymentDetailsException.class, () -> upi.pay(new BigDecimal("-50")));
    }
}