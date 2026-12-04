package hospital.registration;

import hospital.domain.PatientId;
import java.util.concurrent.atomic.AtomicInteger;

public final class SequentialPatientIdGenerator implements PatientIdGenerator {
    private final AtomicInteger seq = new AtomicInteger();
    @Override public PatientId next() { return new PatientId(String.format("P%04d", seq.incrementAndGet())); }
}
