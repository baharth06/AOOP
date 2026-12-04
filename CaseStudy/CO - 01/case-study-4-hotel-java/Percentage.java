import java.math.BigDecimal;
import java.util.Objects;

/** Value object: 0 to 100 inclusive. */
public record Percentage(BigDecimal value) {
    public Percentage {
        Objects.requireNonNull(value);
        if (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("percentage must be 0..100");
    }
    public static Percentage of(String v) { return new Percentage(new BigDecimal(v)); }
}
