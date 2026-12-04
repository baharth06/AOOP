package hospital.diagnostics;

import hospital.domain.Department;
import hospital.domain.Money;
import hospital.domain.Patient;
import java.time.Duration;

public final class MriScan implements Diagnostic, ImagingBased, Schedulable {
    private static final Department RADIOLOGY = new Department("RAD", "Radiology");
    @Override public String name() { return "MRI Scan"; }
    @Override public Department department() { return RADIOLOGY; }
    @Override public Money price() { return Money.of("6000"); }
    @Override public Duration slotLength() { return Duration.ofMinutes(45); }
    @Override public String prepareImaging(Patient p) { return "Metal screening done for " + p.id().value(); }
    @Override public DiagnosticResult perform(Patient p) {
        return new DiagnosticResult(p.id(), name(), "No abnormality detected");
    }
}
