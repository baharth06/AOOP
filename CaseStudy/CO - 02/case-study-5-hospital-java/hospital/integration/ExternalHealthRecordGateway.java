package hospital.integration;

import hospital.domain.Patient;

/** Port for an external healthcare system (national health record, lab network...). */
public interface ExternalHealthRecordGateway {
    void upload(Patient patient);
}
