package hospital.reports;

import hospital.diagnostics.DiagnosticResult;
import java.util.stream.Collectors;

public final class DiagnosticResultsSection implements ReportSection {
    @Override public String title() { return "Diagnostics"; }
    @Override public String render(ReportContext c) {
        if (c.results().isEmpty()) return "none";
        return c.results().stream().map((DiagnosticResult r) -> r.service() + ": " + r.summary())
                .collect(Collectors.joining("; "));
    }
}
