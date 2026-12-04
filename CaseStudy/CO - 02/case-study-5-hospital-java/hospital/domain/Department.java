package hospital.domain;

/** New departments are plain data, not new enum constants, so adding one edits no existing class. */
public record Department(String code, String name) {
    public Department {
        if (code == null || code.isBlank() || name == null || name.isBlank())
            throw new IllegalArgumentException("department code and name required");
    }
}
