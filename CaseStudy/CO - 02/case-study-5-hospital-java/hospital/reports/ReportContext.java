package hospital.reports;

import hospital.billing.Bill;
import hospital.diagnostics.DiagnosticResult;
import hospital.domain.Patient;
import java.util.List;

public record ReportContext(Patient patient, List<DiagnosticResult> results, Bill bill) {}
