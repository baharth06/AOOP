class PercentDiscount implements DiscountPolicy {
    private final int percent;
    PercentDiscount(int percent) {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException();
        this.percent = percent;
    }
    public long finalAmount(long t) { return t - t * percent / 100; }
}
