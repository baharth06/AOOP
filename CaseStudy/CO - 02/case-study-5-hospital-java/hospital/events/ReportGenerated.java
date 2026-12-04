package hospital.events;

import hospital.domain.PatientId;

public record ReportGenerated(PatientId patientId, int sections) implements HospitalEvent {}
