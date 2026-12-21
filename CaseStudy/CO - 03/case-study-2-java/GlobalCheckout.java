class GlobalCheckout implements CheckoutFactory {
    public PaymentMethod payment()    { return new CardPayment(); }
    public DeliveryService delivery() { return new ExpressDelivery(); }
    public Invoice invoice()          { return p -> "Export invoice: " + p; }
}
