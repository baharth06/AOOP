import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/** Aggregate root. The state field is private and changes only through confirm, checkIn, checkOut, cancel. */
public final class Reservation {
    private final ReservationId id;
    private final RoomId roomId;
    private final StayPeriod stay;
    private final Money nightlyRate;
    private final CancellationPolicy policy;
    private ReservationState state = new Requested();

    public Reservation(ReservationId id, RoomId roomId, StayPeriod stay, Money nightlyRate, CancellationPolicy policy) {
        this.id = Objects.requireNonNull(id);
        this.roomId = Objects.requireNonNull(roomId);
        this.stay = Objects.requireNonNull(stay);
        this.nightlyRate = Objects.requireNonNull(nightlyRate);
        this.policy = Objects.requireNonNull(policy);
    }

    public ReservationId id() { return id; }
    public RoomId roomId() { return roomId; }
    public StayPeriod stay() { return stay; }
    public ReservationState state() { return state; }
    public Money totalPrice() { return nightlyRate.times(stay.nights()); }

    public void confirm(PaymentGuarantee g) {
        Objects.requireNonNull(g, "payment guarantee required");
        if (!(state instanceof Requested)) throw illegal("confirm");
        state = new Confirmed(g);
    }

    public void checkIn(LocalDateTime now) {
        if (!(state instanceof Confirmed c)) throw illegal("check in");
        if (!stay.contains(now.toLocalDate())) throw illegal("check in outside stay");
        state = new CheckedIn(c.guarantee(), now);
    }

    public void checkOut(LocalDateTime now) {
        if (!(state instanceof CheckedIn c)) throw illegal("check out");
        state = new Completed(c.at(), now);
    }

    public Money cancel(LocalDate today) {
        Money paid;
        if (state instanceof Requested) paid = nightlyRate.zero();
        else if (state instanceof Confirmed c) paid = c.guarantee().prepaid();
        else throw illegal("cancel");                 // CheckedIn, Completed, Cancelled
        Money refund = policy.refundFor(paid, stay, today);
        state = new Cancelled(today, refund);
        return refund;
    }

    private IllegalStateException illegal(String op) {
        return new IllegalStateException("Cannot " + op + " when " + state);
    }
}
