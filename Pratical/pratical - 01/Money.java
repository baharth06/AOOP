package waypoint.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable amount represented as an exact count of minor currency units. */
public final class Money implements Comparable<Money> {
    public static final Currency INR = Currency.INR;
    public static final Currency USD = Currency.USD;

    private final long paise;
    private final Currency currency;

    private Money(long paise, Currency currency) {
        this.paise = paise;
        this.currency = Objects.requireNonNull(currency, "currency");
    }

    public static Money ofMinor(long amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money rupees(long rupees) {
        return new Money(Math.multiplyExact(rupees, 100L), INR);
    }

    public long minorUnits() { return paise; }
    public Currency currency() { return currency; }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(paise, other.paise), currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.subtractExact(paise, other.paise), currency);
    }

    public Money times(int multiplier) {
        return new Money(Math.multiplyExact(paise, multiplier), currency);
    }

    /** Splits the amount into n near-equal shares; the shares always sum exactly. */
    public List<Money> allocate(int n) {
        if (n <= 0) throw new IllegalArgumentException("n must be positive");
        long quotient = paise / n;
        long remainder = paise % n;
        List<Money> shares = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            long share = quotient + (i < Math.abs(remainder) ? Long.signum(remainder) : 0);
            shares.add(new Money(share, currency));
        }
        return List.copyOf(shares);
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other");
        if (currency != other.currency) throw new CurrencyMismatch(currency, other.currency);
    }

    @Override public int compareTo(Money other) {
        requireSameCurrency(other);
        return Long.compare(paise, other.paise);
    }

    @Override public boolean equals(Object obj) {
        return this == obj || obj instanceof Money other
                && paise == other.paise && currency == other.currency;
    }
    @Override public int hashCode() { return Objects.hash(paise, currency); }
    @Override public String toString() {
        return currency + " " + Math.floorDiv(paise, 100) + "." + String.format("%02d", Math.floorMod(paise, 100));
    }
}
