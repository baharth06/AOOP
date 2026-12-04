package hospital.extension;

import hospital.diagnostics.Diagnostic;
import hospital.diagnostics.DiagnosticResult;
import hospital.diagnostics.ImagingBased;
import hospital.diagnostics.Schedulable;
import hospital.domain.Department;
import hospital.domain.Money;
import hospital.domain.Patient;
import java.time.Duration;

/** NEW diagnostic service added later: plugs into billing, booking, reports and workflows unchanged. */
public final class UltrasoundScan implements Diagnostic, ImagingBased, Schedulable {
    private static final Department RADIOLOGY = new Department("RAD", "Radiology");
    @Override public String name() { return "Ultrasound"; }
    @Override public Department department() { return RADIOLOGY; }
    @Override public Money price() { return Money.of("1500"); }
    @Override public Duration slotLength() { return Duration.ofMinutes(30); }
    @Override public String prepareImaging(Patient p) { return "Gel applied for " + p.id().value(); }
    @Override public DiagnosticResult perform(Patient p) {
        return new DiagnosticResult(p.id(), name(), "Normal study");
    }
}
