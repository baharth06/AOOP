package hospital.domain;

import java.time.LocalDateTime;

/** Half-open interval [start, end): back-to-back appointments do not overlap. */
public record Appointment(String id, PatientId patientId, String resource, Department department,
                          LocalDateTime start, LocalDateTime end) {
    public Appointment {
        if (!start.isBefore(end)) throw new IllegalArgumentException("appointment must have positive length");
    }

    public boolean overlaps(Appointment o) {
        return start.isBefore(o.end) && o.start.isBefore(end);
    }
}
