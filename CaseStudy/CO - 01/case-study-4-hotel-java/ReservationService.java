import java.time.LocalDate;
import java.time.LocalDateTime;

/** Changes the Room and Reservation aggregates together (one transaction in a real system). */
public final class ReservationService {
    public Reservation request(Room room, Reservation r) {
        room.reserve(r.id(), r.stay());     // throws RoomNotAvailable on overlap; nothing else changes
        return r;
    }

    public Money cancel(Room room, Reservation r, LocalDate today) {
        Money refund = r.cancel(today);     // throws if cancellation is not allowed; room untouched
        room.release(r.id());
        return refund;
    }

    public void checkOut(Room room, Reservation r, LocalDateTime now) {
        r.checkOut(now);
        room.release(r.id());
    }
}
