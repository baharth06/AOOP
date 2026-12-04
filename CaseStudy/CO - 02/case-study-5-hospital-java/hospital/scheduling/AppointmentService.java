package hospital.scheduling;

import hospital.diagnostics.Schedulable;
import hospital.domain.Appointment;
import hospital.domain.MedicalService;
import hospital.domain.Patient;
import hospital.events.AppointmentBooked;
import hospital.events.EventPublisher;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/** Books any service that is both a MedicalService and Schedulable - no per-department branches. */
public final class AppointmentService {
    private final AppointmentRepository repository;
    private final EventPublisher events;
    private final AtomicInteger seq = new AtomicInteger();

    public AppointmentService(AppointmentRepository repository, EventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    public <T extends MedicalService & Schedulable> Appointment book(Patient patient, T service, LocalDateTime start) {
        Appointment candidate = new Appointment("APT-" + seq.incrementAndGet(), patient.id(), service.name(),
                service.department(), start, start.plus(service.slotLength()));
        for (Appointment existing : repository.findByResource(service.name()))
            if (existing.overlaps(candidate))
                throw new SlotUnavailableException(service.name() + " is busy at " + start);
        repository.save(candidate);
        events.publish(new AppointmentBooked(candidate));
        return candidate;
    }
}
