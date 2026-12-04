package hospital.integration;

import hospital.events.AppointmentBooked;
import hospital.events.EventListener;

public final class AppointmentReminderListener implements EventListener<AppointmentBooked> {
    private final NotificationService notifier;
    public AppointmentReminderListener(NotificationService notifier) { this.notifier = notifier; }
    @Override public Class<AppointmentBooked> eventType() { return AppointmentBooked.class; }
    @Override public void handle(AppointmentBooked e) {
        notifier.send(e.appointment().patientId().value(),
                "Appointment " + e.appointment().id() + " for " + e.appointment().resource()
                        + " at " + e.appointment().start());
    }
}
