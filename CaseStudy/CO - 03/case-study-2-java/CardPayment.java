class CardPayment implements PaymentMethod, Refundable {
    public Receipt pay(long a) { PaymentMethod.check(a); return new Receipt("PAID", a); }
    public void refund(String id, long a) {
        PaymentMethod.check(a); System.out.println("Card refund " + id);
    }
}
