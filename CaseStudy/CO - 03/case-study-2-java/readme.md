# Case Study 2: E-Commerce Platform
### SOLID Principles and Creational Design Patterns in Java
 
## 1. Overview
The starting point is a single class called `OrderManager` that creates products, takes payments, calculates discounts, prints invoices and schedules delivery. This is a **God Class**. It is hard to read, hard to test, and a change in one feature can break another.
 
This project redesigns it into small types, each with one job, connected through interfaces.
 
## 2. How to run
You need Java 17 or newer. Open a terminal inside this folder:
 
    javac *.java
    java Main
 
## 3. Files in this folder
| Group | Files |
|---|---|
| Payment | `PaymentMethod`, `Refundable`, `Receipt`, `UpiPayment`, `CardPayment`, `CashOnDelivery` |
| Discount | `DiscountPolicy`, `NoDiscount`, `PercentDiscount` |
| Delivery | `DeliveryService`, `StandardDelivery`, `ExpressDelivery`, `SameDayDelivery`, `StorePickup` |
| Products | `Product`, `Electronics`, `Clothing`, `ProductCreator`, `ElectronicsCreator`, `ClothingCreator` |
| Regional family | `CheckoutFactory`, `IndiaCheckout`, `GlobalCheckout`, `Invoice` |
| Order and checkout | `Order`, `CheckoutService`, `Main` |
 
## 4. How an order flows
    Main
     |-- picks a CheckoutFactory (India or Global)
     |-- builds an Order using Order.Builder
     |-- calls CheckoutService.place(order)
              1. DiscountPolicy.finalAmount(total)
              2. PaymentMethod.pay(amount)   (skipped if amount is 0)
              3. Invoice.print(amount)
              4. DeliveryService.schedule(orderId)
 
## 5. SOLID principles
 
### 5.1 Single Responsibility Principle (SRP)
**Meaning:** a class should have only one reason to change.
 
**Before:** `OrderManager` changed for a new category, a new gateway, a marketing offer, a tax rule or a new courier.
 
**After:** each of these has its own type. A new offer touches only discount classes, so payment code stays safe.
 
### 5.2 Open/Closed Principle (OCP)
**Meaning:** open for extension, closed for modification.
 
**Before:**
 
    if (type.equals("CARD")) { ... }
    else if (type.equals("UPI")) { ... }
    // every new mode edits this method
 
**After:** add a new class. `CheckoutService` does not change.
 
    class WalletPayment implements PaymentMethod {
        public Receipt pay(long a) {
            PaymentMethod.check(a);
            return new Receipt("PAID", a);
        }
    }
 
(`WalletPayment` is an example only. It goes in `WalletPayment.java` if you add it.)
 
### 5.3 Liskov Substitution Principle (LSP)
**Meaning:** any subtype must work wherever the base type is expected.
 
**Contract for payments:** the amount must be above 0, and `pay` never returns null.
**Contract for discounts:** the result is between 0 and the total.
 
All three payments accept the same input and return a `Receipt`. Cash on delivery returns `PENDING`, which is a valid status and not an error. `CheckoutService` never needs `instanceof`.
 
### 5.4 Interface Segregation Principle (ISP)
**Meaning:** do not force a class to implement methods it cannot use.
 
Cash on delivery has no online refund in this design. So `refund()` lives in a separate `Refundable` interface, implemented only by `UpiPayment` and `CardPayment`. The bad alternative is a `refund()` that throws `UnsupportedOperationException`, which would also break LSP.
 
### 5.5 Dependency Inversion Principle (DIP)
**Meaning:** high-level code depends on abstractions, not concrete classes.
 
`Order` holds a `PaymentMethod`, a `DeliveryService` and a `DiscountPolicy`. It does not know whether the payment is UPI or card. Only `Main` and the factories choose concrete classes.
 
## 6. Design patterns
 
### 6.1 Factory Method
**Files:** `ProductCreator`, `ElectronicsCreator`, `ClothingCreator`
 
`ProductCreator.list()` checks the name, then calls the abstract `create()`. Each subclass decides which product to return.
 
**Use it when** more product types are expected. **Avoid it when** there are only one or two fixed classes.
 
### 6.2 Abstract Factory
**Files:** `CheckoutFactory`, `IndiaCheckout`, `GlobalCheckout`
 
| Factory | Payment | Delivery | Invoice |
|---|---|---|---|
| India | UPI | Standard | GST |
| Global | Card | Express | Export |
 
It creates related objects together, so an India order gets a GST invoice. **Avoid it when** the objects can be mixed freely.
 
### 6.3 Builder
**File:** `Order`
 
    Order order = new Order.Builder("ORD-1", 100000)
            .payment(new UpiPayment())
            .delivery(new StandardDelivery())
            .discount(new PercentDiscount(10))
            .build();
 
Each value is named, the discount is optional, and `build()` rejects a zero total or a missing payment or delivery.
 
### 6.4 Strategy (supporting pattern)
`PaymentMethod`, `DeliveryService` and `DiscountPolicy` are interchangeable behaviours. Strategy is a behavioural pattern, not a creational one.
 
## 7. Composition over inheritance
| Point | Inheritance | Composition |
|---|---|---|
| 3 payments, 4 deliveries | 12 subclasses | 3 + 4 + 1 = 8 classes |
| After adding one of each | 20 subclasses | 10 classes |
| Change at run time | No | Yes, choose per order |
 
Payment and delivery change independently, so composition is the better choice.
 
## 8. Object creation and lifetime (theory)
**Dependency Injection is used in the code:** `CheckoutService` receives its `Invoice` through the constructor. A test can pass a fake one.
 
The next three are **not implemented** here:
 
| Technique | Possible use | Risk |
|---|---|---|
| Singleton | Read-only configuration | Hidden global access |
| Prototype | Copying a saved order template | Shallow copy shares lists |
| Object Pool | Database connections | Leaks and stale state |
 
**Four costs of Singleton**
1. **Global state:** any code can change it.
2. **Hidden dependencies:** the constructor does not show them.
3. **Testing difficulties:** state carries over between tests.
4. **Lifecycle management:** it is hard to reset or close.
 
## 9. Java concepts used
- **Interfaces** for payment, delivery, discount, invoice and products.
- **Abstract class** `ProductCreator`.
- **Records** `Receipt`, `Electronics` and `Clothing` for simple data.
- **Lambdas** for the invoices.
- **Static nested class** `Order.Builder`.
- **Encapsulation:** the `Order` constructor is private and its fields are final.
- **Polymorphism:** the same `pay()` call behaves differently per class.
 
## 10. Output explained
| Output line | What it shows |
|---|---|
| `ELECTRONICS, CLOTHING` | Factory Method |
| `GST invoice: 90000 \| PAID \| Standard: ORD-1` | India family with 10% discount |
| `Export invoice: 100000 \| PAID \| Express: ORD-2` | Global family, no discount |
| `Invoice: 50000 \| PENDING \| Pickup: ORD-3` | Cash on delivery with store pickup |
| `Same day: ORD-4` | Another delivery method |
| `UPI refund TXN-1`, `Card refund TXN-2` | Only refundable payments |
 
Amounts are in paise, so 90000 is Rs 900.
 
## 11. Limitations
- Payments and refunds are simulated.
- `Order` stores a total, not a list of products.
- A receipt has no transaction ID, so refund IDs in `Main` are sample values.
- Percentage discounts drop fractions of a paisa from the discount.
 
## 12. Viva questions
**Why not keep one class?** It has many reasons to change, so edits are risky.
 
**Factory Method or Abstract Factory?** Factory Method creates one product through a subclass. Abstract Factory creates a family of related objects.
 
**Why is `Refundable` separate?** To avoid forcing cash on delivery to have a method it cannot support.
 
**Why use `long` for money?** `double` can cause rounding errors.
 
**When is Builder unnecessary?** When an object has only one or two required fields.
 
