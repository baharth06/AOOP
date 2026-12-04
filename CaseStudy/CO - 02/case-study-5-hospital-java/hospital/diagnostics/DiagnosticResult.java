package hospital.diagnostics;

import hospital.domain.PatientId;

public record DiagnosticResult(PatientId patientId, String service, String summary) {}
