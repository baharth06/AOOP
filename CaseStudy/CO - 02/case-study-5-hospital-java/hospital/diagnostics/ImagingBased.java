package hospital.diagnostics;

import hospital.domain.Patient;

/** ISP role: only tests that need imaging preparation. */
public interface ImagingBased {
    String prepareImaging(Patient patient);
}
