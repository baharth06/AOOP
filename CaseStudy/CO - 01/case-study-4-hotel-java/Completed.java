import java.time.LocalDateTime;

public record Completed(LocalDateTime checkedInAt, LocalDateTime checkedOutAt) implements ReservationState {}
