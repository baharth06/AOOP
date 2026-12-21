class Order {
    final String id; final long total; final PaymentMethod payment;
    final DeliveryService delivery; final DiscountPolicy discount;
    private Order(Builder b) {
        id = b.id; total = b.total; payment = b.payment;
        delivery = b.delivery; discount = b.discount;
    }
    static class Builder {
        private final String id; private final long total;
        private PaymentMethod payment; private DeliveryService delivery;
        private DiscountPolicy discount = new NoDiscount();   // optional
        Builder(String id, long total) { this.id = id; this.total = total; }
        Builder payment(PaymentMethod p)    { payment = p; return this; }
        Builder delivery(DeliveryService d) { delivery = d; return this; }
        Builder discount(DiscountPolicy d)  { discount = d; return this; }
        Order build() {
            if (total <= 0 || payment == null || delivery == null || discount == null)
                throw new IllegalStateException("Invalid or incomplete order");
            return new Order(this);
        }
    }
}
