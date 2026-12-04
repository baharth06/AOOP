package hospital.events;

import hospital.domain.Appointment;

public record AppointmentBooked(Appointment appointment) implements HospitalEvent {}
