import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Value object (DateRange). Half-open [checkIn, checkOut): the check-out day is exclusive. */
public final class StayPeriod {
    private final LocalDate checkIn;
    private final LocalDate checkOut;

    private StayPeriod(LocalDate in, LocalDate out) { checkIn = in; checkOut = out; }

    public static StayPeriod of(LocalDate in, LocalDate out) {
        Objects.requireNonNull(in, "checkIn");
        Objects.requireNonNull(out, "checkOut");
        if (!in.isBefore(out)) throw new IllegalArgumentException("min 1 night");
        return new StayPeriod(in, out);
    }

    public long nights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }

    public boolean overlaps(StayPeriod o) { return checkIn.isBefore(o.checkOut) && o.checkIn.isBefore(checkOut); }

    public boolean contains(LocalDate d) { return !d.isBefore(checkIn) && d.isBefore(checkOut); }

    public LocalDate checkIn() { return checkIn; }

    public LocalDate checkOut() { return checkOut; }

    @Override public boolean equals(Object x) {
        return x instanceof StayPeriod s && checkIn.equals(s.checkIn) && checkOut.equals(s.checkOut);
    }
    @Override public int hashCode() { return Objects.hash(checkIn, checkOut); }
    @Override public String toString() { return "[" + checkIn + ", " + checkOut + ")"; }
}
