package hospital.registration;

import hospital.domain.PatientId;

public interface PatientIdGenerator {
    PatientId next();
}
