package hospital.reports;

public final class PatientDetailsSection implements ReportSection {
    @Override public String title() { return "Patient"; }
    @Override public String render(ReportContext c) {
        return c.patient().name() + " (" + c.patient().id().value() + "), age " + c.patient().age();
    }
}
