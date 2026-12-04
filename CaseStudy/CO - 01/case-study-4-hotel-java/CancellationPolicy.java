import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

/** Value object: the one documented place where refunds are computed. */
public final class CancellationPolicy {
    private final int fullRefundDays;     // cancel at least this many days before check-in: full refund
    private final int partialRefundDays;  // at least this many days before: partial refund
    private final Percentage partial;

    public CancellationPolicy(int fullRefundDays, int partialRefundDays, Percentage partial) {
        if (partialRefundDays < 0 || fullRefundDays < partialRefundDays)
            throw new IllegalArgumentException("need fullRefundDays >= partialRefundDays >= 0");
        this.fullRefundDays = fullRefundDays;
        this.partialRefundDays = partialRefundDays;
        this.partial = partial;
    }

    public Money refundFor(Money paid, StayPeriod stay, LocalDate cancelledOn) {
        long days = ChronoUnit.DAYS.between(cancelledOn, stay.checkIn());
        if (days >= fullRefundDays) return paid;
        if (days >= partialRefundDays) return paid.times(partial);   // HALF_EVEN
        return paid.zero();                                          // late, or on/after check-in date
    }
}
