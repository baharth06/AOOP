package hospital.integration;

import hospital.events.EventListener;
import hospital.events.HospitalEvent;
import java.util.function.Consumer;

/** Listens to every event type. */
public final class AuditLogListener implements EventListener<HospitalEvent> {
    private final Consumer<String> sink;
    public AuditLogListener(Consumer<String> sink) { this.sink = sink; }
    @Override public Class<HospitalEvent> eventType() { return HospitalEvent.class; }
    @Override public void handle(HospitalEvent e) { sink.accept("[AUDIT] " + e.getClass().getSimpleName()); }
}
