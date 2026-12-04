package waypoint.model;

import java.time.Instant;
import java.util.Objects;

/** Ticket lifecycle: open -> closed. A closed ticket can never reopen. */
public final class Ticket {
    private final TicketId id;
    private final SpotId spotId;
    private final Instant entry;
    private Instant exit;
    private Money fare;

    private Ticket(TicketId id, SpotId spotId, Instant entry) {
        this.id = Objects.requireNonNull(id, "id");
        this.spotId = Objects.requireNonNull(spotId, "spotId");
        this.entry = Objects.requireNonNull(entry, "entry");
    }

    public static Ticket open(TicketId id, SpotId spotId, Instant entry) {
        return new Ticket(id, spotId, entry);
    }

    public boolean isOpen() { return exit == null; }
    public TicketId id() { return id; }
    public SpotId spotId() { return spotId; }
    public Instant entry() { return entry; }
    public Instant exit() { return exit; }
    public Money fare() { return fare; }

    public Money close(Instant at, FarePolicy policy) {
        if (!isOpen()) throw new TicketAlreadyClosed(id);
        Objects.requireNonNull(at, "exit time");
        Objects.requireNonNull(policy, "fare policy");
        if (at.isBefore(entry)) throw new IllegalArgumentException("Exit cannot be before entry");
        Money calculated = Objects.requireNonNull(policy.fareFor(entry, at, spotId), "fare policy result");
        if (calculated.minorUnits() < 0) throw new IllegalArgumentException("Fare cannot be negative");
        // Commit both lifecycle fields only after all validation and policy work succeeds.
        exit = at;
        fare = calculated;
        return fare;
    }
}
