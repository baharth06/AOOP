package hospital.reports;

import hospital.events.EventPublisher;
import hospital.events.ReportGenerated;
import java.util.List;

public final class MedicalReportGenerator {
    private final List<ReportSection> sections;
    private final EventPublisher events;

    public MedicalReportGenerator(List<ReportSection> sections, EventPublisher events) {
        this.sections = List.copyOf(sections);
        this.events = events;
    }

    public String generate(ReportContext context) {
        StringBuilder sb = new StringBuilder("MEDICAL REPORT\n");
        for (ReportSection s : sections) sb.append("  ").append(s.title()).append(": ").append(s.render(context)).append('\n');
        events.publish(new ReportGenerated(context.patient().id(), sections.size()));
        return sb.toString();
    }
}
