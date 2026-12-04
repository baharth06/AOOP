public record RoomId(String value) {
    public RoomId { if (value == null || value.isBlank()) throw new IllegalArgumentException("room id required"); }
}
