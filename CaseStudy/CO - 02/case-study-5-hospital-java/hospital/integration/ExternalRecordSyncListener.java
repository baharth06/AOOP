package hospital.integration;

import hospital.events.EventListener;
import hospital.events.PatientRegistered;

public final class ExternalRecordSyncListener implements EventListener<PatientRegistered> {
    private final ExternalHealthRecordGateway gateway;
    public ExternalRecordSyncListener(ExternalHealthRecordGateway gateway) { this.gateway = gateway; }
    @Override public Class<PatientRegistered> eventType() { return PatientRegistered.class; }
    @Override public void handle(PatientRegistered e) { gateway.upload(e.patient()); }
}
