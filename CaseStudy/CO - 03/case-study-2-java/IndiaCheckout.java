class IndiaCheckout implements CheckoutFactory {
    public PaymentMethod payment()    { return new UpiPayment(); }
    public DeliveryService delivery() { return new StandardDelivery(); }
    public Invoice invoice()          { return p -> "GST invoice: " + p; }
}
