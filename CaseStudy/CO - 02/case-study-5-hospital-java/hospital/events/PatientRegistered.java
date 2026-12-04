package hospital.events;

import hospital.domain.Patient;

public record PatientRegistered(Patient patient) implements HospitalEvent {}
