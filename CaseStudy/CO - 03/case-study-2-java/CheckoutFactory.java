interface CheckoutFactory {
    PaymentMethod payment();
    DeliveryService delivery();
    Invoice invoice();
}
