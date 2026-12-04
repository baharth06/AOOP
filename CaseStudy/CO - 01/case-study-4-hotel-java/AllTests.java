import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dependency-free tests: java AllTests (exit code 1 on failure). */
public class AllTests {
    static int passed, failed;
    interface Check { void run() throws Exception; }
    static void test(String n, Check c) {
        try { c.run(); passed++; System.out.println("PASS  " + n); }
        catch (Throwable t) { failed++; System.out.println("FAIL  " + n + " -> " + t); }
    }
    static void require(boolean b, String m) { if (!b) throw new AssertionError(m); }
    static <T extends Throwable> void expect(Class<T> type, Runnable r) {
        try { r.run(); } catch (Throwable t) { if (type.isInstance(t)) return; throw new AssertionError("expected " + type.getSimpleName() + " got " + t); }
        throw new AssertionError("expected " + type.getSimpleName());
    }
    static LocalDate d(int day) { return LocalDate.of(2026, 6, day); }
    static StayPeriod stay(int a, int b) { return StayPeriod.of(d(a), d(b)); }
    static final CancellationPolicy POLICY = new CancellationPolicy(7, 2, Percentage.of("50"));
    static Reservation res(String id, int in, int out) {
        return new Reservation(new ReservationId(id), new RoomId("R1"), stay(in, out), Money.of("4000"), POLICY);
    }
    static PaymentGuarantee guarantee(String amt) { return new PaymentGuarantee(PaymentGuarantee.Kind.DEPOSIT, "REF", Money.of(amt)); }

    public static void main(String[] args) {
        test("StayPeriod rejects zero-night, reversed and null dates", () -> {
            expect(IllegalArgumentException.class, () -> StayPeriod.of(d(10), d(10)));
            expect(IllegalArgumentException.class, () -> StayPeriod.of(d(13), d(10)));
            expect(NullPointerException.class, () -> StayPeriod.of(null, d(10)));
            expect(NullPointerException.class, () -> StayPeriod.of(d(10), null));
        });
        test("StayPeriod nights, contains (check-out day exclusive), equality", () -> {
            require(stay(10, 13).nights() == 3, "3 nights");
            require(stay(10, 13).contains(d(10)) && stay(10, 13).contains(d(12)), "inside");
            require(!stay(10, 13).contains(d(13)) && !stay(10, 13).contains(d(9)), "outside");
            require(stay(10, 13).equals(stay(10, 13)) && stay(10, 13).hashCode() == stay(10, 13).hashCode(), "value equality");
        });
        test("overlaps: shared night overlaps, same-day turnover does not", () -> {
            require(stay(10, 13).overlaps(stay(12, 15)) && stay(12, 15).overlaps(stay(10, 13)), "shared night");
            require(stay(10, 13).overlaps(stay(11, 12)), "contained");
            require(!stay(10, 13).overlaps(stay(13, 15)) && !stay(13, 15).overlaps(stay(10, 13)), "turnover");
        });
        test("Room rejects overlapping stays, allows turnover, release frees nights", () -> {
            Room room = new Room(new RoomId("R1"));
            room.reserve(new ReservationId("A"), stay(10, 13));
            expect(RoomNotAvailable.class, () -> room.reserve(new ReservationId("B"), stay(12, 14)));
            room.reserve(new ReservationId("C"), stay(13, 15));
            room.release(new ReservationId("A"));
            room.reserve(new ReservationId("D"), stay(10, 13));
            require(room.activeStays() == 2, "C and D active");
        });
        test("Failed reserve does not change the room or its version", () -> {
            Room room = new Room(new RoomId("R1"));
            room.reserve(new ReservationId("A"), stay(10, 13));
            long v = room.version();
            expect(RoomNotAvailable.class, () -> room.reserve(new ReservationId("B"), stay(11, 12)));
            require(room.version() == v && room.activeStays() == 1, "unchanged");
        });
        test("Identifiers must be non-blank", () -> {
            expect(IllegalArgumentException.class, () -> new RoomId(" "));
            expect(IllegalArgumentException.class, () -> new ReservationId(null));
        });
        test("PaymentGuarantee needs kind, reference and prepaid amount", () -> {
            expect(IllegalArgumentException.class, () -> new PaymentGuarantee(PaymentGuarantee.Kind.CARD_ON_FILE, " ", Money.of("1")));
            expect(NullPointerException.class, () -> new PaymentGuarantee(null, "R", Money.of("1")));
            expect(NullPointerException.class, () -> new PaymentGuarantee(PaymentGuarantee.Kind.DEPOSIT, "R", null));
        });
        test("Confirm needs a guarantee and only works from Requested", () -> {
            Reservation r = res("A", 10, 13);
            expect(NullPointerException.class, () -> r.confirm(null));
            require(r.state() instanceof Requested, "still requested");
            r.confirm(guarantee("4000"));
            require(r.state() instanceof Confirmed, "confirmed");
            expect(IllegalStateException.class, () -> r.confirm(guarantee("4000")));
        });
        test("Check-in only when Confirmed and inside the stay; check-out only after check-in", () -> {
            Reservation r = res("A", 10, 13);
            expect(IllegalStateException.class, () -> r.checkIn(LocalDateTime.of(2026, 6, 10, 15, 0)));   // not confirmed
            r.confirm(guarantee("4000"));
            expect(IllegalStateException.class, () -> r.checkIn(LocalDateTime.of(2026, 6, 9, 15, 0)));    // too early
            expect(IllegalStateException.class, () -> r.checkIn(LocalDateTime.of(2026, 6, 13, 15, 0)));   // check-out day
            expect(IllegalStateException.class, () -> r.checkOut(LocalDateTime.of(2026, 6, 13, 11, 0)));  // not checked in
            r.checkIn(LocalDateTime.of(2026, 6, 10, 15, 0));
            r.checkOut(LocalDateTime.of(2026, 6, 13, 11, 0));
            require(r.state() instanceof Completed, "completed");
        });
        test("Cancel: not allowed after check-in; Completed and Cancelled are final", () -> {
            Reservation r = res("A", 10, 13);
            r.confirm(guarantee("4000"));
            r.checkIn(LocalDateTime.of(2026, 6, 10, 15, 0));
            expect(IllegalStateException.class, () -> r.cancel(d(11)));
            r.checkOut(LocalDateTime.of(2026, 6, 13, 11, 0));
            expect(IllegalStateException.class, () -> r.cancel(d(14)));
            Reservation c = res("B", 10, 13);
            c.cancel(d(1));
            expect(IllegalStateException.class, () -> c.cancel(d(2)));
            expect(IllegalStateException.class, () -> c.confirm(guarantee("1")));
        });
        test("Requested to Cancelled refunds zero (nothing paid)", () -> {
            Reservation r = res("A", 10, 13);
            require(r.cancel(d(1)).equals(Money.of("0")), "zero");
        });
        test("Refund policy: full, partial 50% (HALF_EVEN), none; never above paid", () -> {
            Money paid = Money.of("4000");
            require(POLICY.refundFor(paid, stay(20, 23), d(5)).equals(paid), "15 days: full");
            require(POLICY.refundFor(paid, stay(20, 23), d(13)).equals(paid), "7 days: full");
            require(POLICY.refundFor(paid, stay(20, 23), d(14)).equals(Money.of("2000")), "6 days: 50%");
            require(POLICY.refundFor(paid, stay(20, 23), d(18)).equals(Money.of("2000")), "2 days: 50%");
            require(POLICY.refundFor(paid, stay(20, 23), d(19)).equals(Money.of("0")), "1 day: none");
            require(POLICY.refundFor(paid, stay(20, 23), d(25)).equals(Money.of("0")), "after check-in date: none");
            require(!POLICY.refundFor(Money.of("0.05"), stay(20, 23), d(14)).isGreaterThan(Money.of("0.05")), "never above paid");
            expect(IllegalArgumentException.class, () -> new CancellationPolicy(1, 5, Percentage.of("50")));
        });
        test("Confirmed cancellation refunds per policy and records the refund", () -> {
            Reservation r = res("A", 20, 23);
            r.confirm(guarantee("4000"));
            Money refund = r.cancel(d(14));
            require(refund.equals(Money.of("2000")), "50%");
            require(r.state() instanceof Cancelled c && c.refund().equals(refund) && c.on().equals(d(14)), "state recorded");
        });
        test("Money: exact, HALF_EVEN, never negative; Percentage 0..100", () -> {
            require(Money.of("0.125").equals(Money.of("0.12")) && Money.of("0.135").equals(Money.of("0.14")), "half-even");
            expect(IllegalArgumentException.class, () -> Money.of("-1"));
            expect(IllegalArgumentException.class, () -> Percentage.of("101"));
            expect(IllegalArgumentException.class, () -> Percentage.of("-1"));
            require(res("A", 10, 13).totalPrice().equals(Money.of("12000")), "3 nights x 4000");
        });
        test("ReservationService: cancel releases the room; rejected cancel keeps it held", () -> {
            Room room = new Room(new RoomId("R1"));
            ReservationService svc = new ReservationService();
            Reservation r = svc.request(room, res("A", 10, 13));
            r.confirm(guarantee("4000"));
            r.checkIn(LocalDateTime.of(2026, 6, 10, 15, 0));
            expect(IllegalStateException.class, () -> svc.cancel(room, r, d(11)));
            require(room.activeStays() == 1, "still held after rejected cancel");
            svc.checkOut(room, r, LocalDateTime.of(2026, 6, 13, 11, 0));
            require(room.activeStays() == 0, "released at check-out");
            Reservation x = svc.request(room, res("X", 10, 13));
            svc.cancel(room, x, d(1));
            svc.request(room, res("Y", 10, 13));   // same nights are free again
        });
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
