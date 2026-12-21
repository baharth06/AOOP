interface DiscountPolicy {     // contract: 0 <= result <= total
    long finalAmount(long total);
}
