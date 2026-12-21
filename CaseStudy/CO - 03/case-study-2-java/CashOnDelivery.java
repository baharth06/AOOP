class CashOnDelivery implements PaymentMethod {   // no fake refund()
    public Receipt pay(long a) { PaymentMethod.check(a); return new Receipt("PENDING", a); }
}
