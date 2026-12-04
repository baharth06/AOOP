package hospital.diagnostics;

import hospital.domain.Patient;

/** ISP in action: depends on exactly the two roles it uses. */
public final class LabWorkflow {
    public <T extends Diagnostic & SampleBased> DiagnosticResult run(T test, Patient patient) {
        test.collectSample(patient);
        return test.perform(patient);
    }
}
