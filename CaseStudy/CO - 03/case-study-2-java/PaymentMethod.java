interface PaymentMethod {      // contract: paise > 0, never returns null
    Receipt pay(long paise);
    static void check(long paise) {
        if (paise <= 0) throw new IllegalArgumentException("Invalid amount");
    }
}
