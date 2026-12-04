package hospital.diagnostics;

import hospital.domain.MedicalService;
import hospital.domain.Patient;

/**
 * Contract every diagnostic must honour so any one can replace another (LSP):
 * perform() accepts any non-null patient, never returns null, never throws
 * UnsupportedOperationException, and the result belongs to the same patient.
 * Capabilities that only some diagnostics have live in separate small interfaces (ISP).
 */
public interface Diagnostic extends MedicalService {
    DiagnosticResult perform(Patient patient);
}
