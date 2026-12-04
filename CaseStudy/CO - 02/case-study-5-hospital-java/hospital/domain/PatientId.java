package hospital.domain;

public record PatientId(String value) {
    public PatientId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("patient id required");
    }
}
