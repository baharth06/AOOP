package hospital.integration;

import hospital.events.EventListener;
import hospital.events.PatientRegistered;

public final class WelcomeSmsListener implements EventListener<PatientRegistered> {
    private final NotificationService notifier;
    public WelcomeSmsListener(NotificationService notifier) { this.notifier = notifier; }
    @Override public Class<PatientRegistered> eventType() { return PatientRegistered.class; }
    @Override public void handle(PatientRegistered e) {
        notifier.send(e.patient().phone(), "Welcome " + e.patient().name() + ", your ID is " + e.patient().id().value());
    }
}
