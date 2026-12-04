package hospital.diagnostics;

import hospital.domain.Department;
import hospital.domain.Money;
import hospital.domain.Patient;
import java.time.Duration;

public final class XRay implements Diagnostic, ImagingBased, Schedulable {
    private static final Department RADIOLOGY = new Department("RAD", "Radiology");
    @Override public String name() { return "X-Ray"; }
    @Override public Department department() { return RADIOLOGY; }
    @Override public Money price() { return Money.of("800"); }
    @Override public Duration slotLength() { return Duration.ofMinutes(15); }
    @Override public String prepareImaging(Patient p) { return "Shielding applied for " + p.id().value(); }
    @Override public DiagnosticResult perform(Patient p) {
        return new DiagnosticResult(p.id(), name(), "No fracture detected");
    }
}
