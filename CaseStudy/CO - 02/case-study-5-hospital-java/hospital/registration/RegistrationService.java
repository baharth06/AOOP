package hospital.registration;

import hospital.domain.Patient;
import hospital.events.EventPublisher;
import hospital.events.PatientRegistered;
import java.util.List;

/**
 * SRP: one job - coordinate registration. Validation lives in rules, storage in the repository,
 * id creation in the generator, side effects (SMS, sync, audit) in listeners.
 * DIP: depends only on abstractions injected through the constructor.
 */
public final class RegistrationService {
    private final List<RegistrationRule> rules;
    private final PatientRepository repository;
    private final PatientIdGenerator ids;
    private final EventPublisher events;

    public RegistrationService(List<RegistrationRule> rules, PatientRepository repository,
                               PatientIdGenerator ids, EventPublisher events) {
        this.rules = List.copyOf(rules);
        this.repository = repository;
        this.ids = ids;
        this.events = events;
    }

    public Patient register(RegistrationRequest request) {
        for (RegistrationRule rule : rules) rule.check(request);
        Patient patient = new Patient(ids.next(), request.name().trim(), request.age(), request.phone());
        repository.save(patient);
        events.publish(new PatientRegistered(patient));
        return patient;
    }
}
