import java.time.LocalDateTime;

public record CheckedIn(PaymentGuarantee guarantee, LocalDateTime at) implements ReservationState {}
