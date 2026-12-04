import java.time.LocalDate;

public record Cancelled(LocalDate on, Money refund) implements ReservationState {}
