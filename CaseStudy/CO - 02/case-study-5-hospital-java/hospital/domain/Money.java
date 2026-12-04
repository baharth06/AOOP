package hospital.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Value object for money: exact decimal arithmetic, never negative, 2 decimals, HALF_EVEN. */
public record Money(BigDecimal amount) implements Comparable<Money> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) throw new IllegalArgumentException("Money cannot be negative: " + amount);
        amount = amount.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static Money of(String value) { return new Money(new BigDecimal(value)); }

    public Money plus(Money o) { return new Money(amount.add(o.amount)); }

    public Money minus(Money o) { return new Money(amount.subtract(o.amount)); }

    public Money percent(int pct) {
        return new Money(amount.multiply(BigDecimal.valueOf(pct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
    }

    public boolean isGreaterThan(Money o) { return compareTo(o) > 0; }

    @Override public int compareTo(Money o) { return amount.compareTo(o.amount); }

    @Override public String toString() { return "INR " + amount.toPlainString(); }
}
