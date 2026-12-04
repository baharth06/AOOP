import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Value object: exact decimal, never negative, 2 decimals, HALF_EVEN. */
public record Money(BigDecimal amount) {
    public Money {
        Objects.requireNonNull(amount);
        if (amount.signum() < 0) throw new IllegalArgumentException("money cannot be negative");
        amount = amount.setScale(2, RoundingMode.HALF_EVEN);
    }
    public static Money of(String v) { return new Money(new BigDecimal(v)); }
    public Money zero() { return new Money(BigDecimal.ZERO); }
    public Money plus(Money o) { return new Money(amount.add(o.amount)); }
    public Money times(long n) { return new Money(amount.multiply(BigDecimal.valueOf(n))); }
    public Money times(Percentage p) {
        return new Money(amount.multiply(p.value()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
    }
    public boolean isGreaterThan(Money o) { return amount.compareTo(o.amount) > 0; }
    @Override public String toString() { return "INR " + amount.toPlainString(); }
}
