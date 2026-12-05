# Payment Processing System (Week 6 – Java Programming Internship)

A modular, object-oriented **Payment Processing System** built in Java (Maven) as part of the **Next Gen Software Hub** 16-Week Java Programming Internship.

## Features
- **Multiple Payment Methods:** Cash, Card, UPI, and Online NetBanking.
- **Abstraction & Multiple Interfaces:** Uses `PaymentMethod` and `Refundable` interfaces alongside an `AbstractPayment` template class.
- **Validation & Custom Exceptions:** Validates card numbers, CVV, expiry, UPI IDs, OTPs, transfer limits, and balances using custom exceptions (`InvalidPaymentDetailsException`, `InsufficientFundsException`, `PaymentProcessingException`).
- **Transaction Handling:** Uses `try-catch-finally` in `PaymentProcessor` to log both successful and failed attempts.
- **Unit Testing:** Covered with 8 JUnit 5 test cases.

## UML Class Diagram

```mermaid
classDiagram
    class PaymentMethod {
        <<interface>>
        +validateDetails() void
        +pay(BigDecimal amount) PaymentReceipt
        +getMethodName() String
    }

    class Refundable {
        <<interface>>
        +refund(String transactionId, BigDecimal amount) PaymentReceipt
    }

    class AbstractPayment {
        <<abstract>>
        +pay(BigDecimal amount) PaymentReceipt
        #validateAmount(BigDecimal amount) void
        #executePayment(BigDecimal amount)* PaymentReceipt
    }

    class CashPayment
    class CardPayment
    class UpiPayment
    class OnlinePayment
    class PaymentProcessor

    PaymentMethod <|.. AbstractPayment
    AbstractPayment <|-- CashPayment
    AbstractPayment <|-- CardPayment
    AbstractPayment <|-- UpiPayment
    AbstractPayment <|-- OnlinePayment
    Refundable <|.. CardPayment
    Refundable <|.. UpiPayment
    Refundable <|.. OnlinePayment
    PaymentProcessor --> PaymentMethod
```

## How to Run

### Run Unit Tests
```bash
mvn test
```

### Run Main Demo
**Windows (PowerShell):**
```powershell
mvn compile exec:java "-Dexec.mainClass=com.ngsh.payment.Main"
```

**macOS / Linux / Git Bash:**
```bash
mvn compile exec:java -Dexec.mainClass="com.ngsh.payment.Main"
```