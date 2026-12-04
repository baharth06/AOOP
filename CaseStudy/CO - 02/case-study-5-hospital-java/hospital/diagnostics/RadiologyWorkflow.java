package hospital.diagnostics;

import hospital.domain.Patient;

public final class RadiologyWorkflow {
    public <T extends Diagnostic & ImagingBased> DiagnosticResult run(T scan, Patient patient) {
        scan.prepareImaging(patient);
        return scan.perform(patient);
    }
}
