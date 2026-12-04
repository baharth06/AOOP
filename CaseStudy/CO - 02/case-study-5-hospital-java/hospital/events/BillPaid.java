package hospital.events;

import hospital.domain.Money;
import hospital.domain.PatientId;

public record BillPaid(PatientId patientId, Money amount, String method, String reference) implements HospitalEvent {}
