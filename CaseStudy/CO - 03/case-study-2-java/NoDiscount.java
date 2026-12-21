class NoDiscount implements DiscountPolicy {
    public long finalAmount(long t) { return t; }
}
