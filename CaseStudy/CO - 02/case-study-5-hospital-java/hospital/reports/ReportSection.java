package hospital.reports;

/** OCP extension point: a department adds its own section as a new class. */
public interface ReportSection {
    String title();
    String render(ReportContext context);
}
