# Payment Processing System (Week 6 – Java Programming Internship)

A modular, object-oriented **Payment Processing System** built in Java (Maven) as part of the **Next Gen Software Hub** 16-Week Java Programming Internship.

## Prerequisites
- **Java 17 or higher** (compiled with `--release 17`, verified on Eclipse Temurin JDK 25)
- **Apache Maven 3.8+**

## Features
- **Multiple Payment Methods:** Cash, Card, UPI, and Online NetBanking.
- **Abstraction & Multiple Interfaces:** Uses `PaymentMethod` and `Refundable` interfaces alongside an `AbstractPayment` template class.
- **Validation & Custom Exceptions:** Validates card numbers, CVV, non-expired expiry dates, UPI IDs, OTPs, transfer limits, and balances using custom exceptions (`InvalidPaymentDetailsException`, `InsufficientFundsException`, `PaymentProcessingException`).
- **Safe Refund & Transaction Handling:** Tracks transactions by ID in `PaymentProcessor` to verify transaction existence, success status, refund amount bounds, and prevent duplicate refunds, with `try-catch-finally` transaction logging.
- **Unit Testing:** Covered with 13 JUnit 5 test cases.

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

    class PaymentReceipt {
        <<record>>
        +String transactionId
        +String paymentMethod
        +BigDecimal amount
        +PaymentStatus status
        +LocalDateTime timestamp
        +String message
    }

    class PaymentProcessingException
    class InvalidPaymentDetailsException
    class InsufficientFundsException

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
    AbstractPayment ..> PaymentReceipt
    PaymentMethod ..> PaymentProcessingException
    PaymentProcessingException <|-- InvalidPaymentDetailsException
    PaymentProcessingException <|-- InsufficientFundsException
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