package hospital.registration;

import hospital.domain.Patient;
import hospital.domain.PatientId;
import java.util.Optional;

/** Persistence port (DIP). */
public interface PatientRepository {
    void save(Patient patient);
    Optional<Patient> findById(PatientId id);
    int count();
}
