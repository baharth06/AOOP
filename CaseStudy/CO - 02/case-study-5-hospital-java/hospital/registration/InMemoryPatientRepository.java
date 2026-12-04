package hospital.registration;

import hospital.domain.Patient;
import hospital.domain.PatientId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryPatientRepository implements PatientRepository {
    private final Map<PatientId, Patient> store = new LinkedHashMap<>();
    @Override public void save(Patient p) { store.put(p.id(), p); }
    @Override public Optional<Patient> findById(PatientId id) { return Optional.ofNullable(store.get(id)); }
    @Override public int count() { return store.size(); }
}
