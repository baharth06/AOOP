import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        CancellationPolicy policy = new CancellationPolicy(7, 2, Percentage.of("50"));
        Room room = new Room(new RoomId("R101"));
        ReservationService svc = new ReservationService();
        Money rate = Money.of("4000");

        StayPeriod june10to13 = StayPeriod.of(LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 13));
        Reservation a = svc.request(room, new Reservation(new ReservationId("A1"), room.id(), june10to13, rate, policy));
        System.out.println("A1 requested, " + june10to13.nights() + " nights, total " + a.totalPrice());

        try {
            svc.request(room, new Reservation(new ReservationId("B1"), room.id(),
                    StayPeriod.of(LocalDate.of(2026, 6, 12), LocalDate.of(2026, 6, 15)), rate, policy));
        } catch (RoomNotAvailable e) { System.out.println("Overlap rejected: " + e.getMessage()); }

        Reservation c = svc.request(room, new Reservation(new ReservationId("C1"), room.id(),
                StayPeriod.of(LocalDate.of(2026, 6, 13), LocalDate.of(2026, 6, 15)), rate, policy));
        System.out.println("C1 accepted: same-day check-out (A1) and check-in (C1) on 13 June is allowed");

        try { a.confirm(null); } catch (NullPointerException e) { System.out.println("Confirm without guarantee rejected: " + e.getMessage()); }

        a.confirm(new PaymentGuarantee(PaymentGuarantee.Kind.DEPOSIT, "DEP-1", Money.of("4000")));
        a.checkIn(LocalDateTime.of(2026, 6, 10, 15, 0));
        try { svc.cancel(room, a, LocalDate.of(2026, 6, 11)); }
        catch (IllegalStateException e) { System.out.println("Cancel after check-in rejected: " + e.getMessage()); }
        svc.checkOut(room, a, LocalDateTime.of(2026, 6, 13, 11, 0));
        System.out.println("A1 state: " + a.state().getClass().getSimpleName());

        c.confirm(new PaymentGuarantee(PaymentGuarantee.Kind.CARD_ON_FILE, "CARD-9", Money.of("4000")));
        System.out.println("C1 cancelled 10 days early, refund " + svc.cancel(room, c, LocalDate.of(2026, 6, 3)));
    }
}
