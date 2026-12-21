// Dependency Injection: dependencies are visible and replaceable
class CheckoutService {
    private final Invoice invoice;
    CheckoutService(Invoice invoice) { this.invoice = invoice; }
    String place(Order o) {
        long amount = o.discount.finalAmount(o.total);
        String status = amount > 0 ? o.payment.pay(amount).status() : "FREE";
        return invoice.print(amount) + " | " + status
                + " | " + o.delivery.schedule(o.id);
    }
}
