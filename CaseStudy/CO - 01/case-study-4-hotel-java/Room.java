import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Aggregate: enforces "no two active stays share a night". */
public final class Room {
    private final RoomId id;
    private final Map<ReservationId, StayPeriod> active = new HashMap<>();
    private long version;   // optimistic lock on save (persistence layer)

    public Room(RoomId id) { this.id = Objects.requireNonNull(id); }

    public RoomId id() { return id; }
    public long version() { return version; }
    public int activeStays() { return active.size(); }

    public void reserve(ReservationId rid, StayPeriod stay) {
        for (StayPeriod s : active.values())
            if (s.overlaps(stay)) throw new RoomNotAvailable(id, stay);
        active.put(rid, stay);
        version++;
    }

    public void release(ReservationId rid) {
        if (active.remove(rid) != null) version++;
    }
}
