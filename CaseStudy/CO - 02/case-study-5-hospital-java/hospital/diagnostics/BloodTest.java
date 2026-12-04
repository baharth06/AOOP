package hospital.diagnostics;

import hospital.domain.Department;
import hospital.domain.Money;
import hospital.domain.Patient;

public final class BloodTest implements Diagnostic, SampleBased {
    private static final Department LAB = new Department("LAB", "Pathology Lab");
    @Override public String name() { return "Blood Test"; }
    @Override public Department department() { return LAB; }
    @Override public Money price() { return Money.of("500"); }
    @Override public String collectSample(Patient p) { return "SAMPLE-" + p.id().value(); }
    @Override public DiagnosticResult perform(Patient p) {
        return new DiagnosticResult(p.id(), name(), "Blood counts within reference range");
    }
}
