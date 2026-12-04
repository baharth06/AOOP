public record ReservationId(String value) {
    public ReservationId { if (value == null || value.isBlank()) throw new IllegalArgumentException("reservation id required"); }
}
