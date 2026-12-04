public class RoomNotAvailable extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public RoomNotAvailable(RoomId id, StayPeriod stay) { super("Room " + id.value() + " is not available for " + stay); }
}
