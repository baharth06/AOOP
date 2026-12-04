package hospital.diagnostics;

import hospital.domain.Patient;

/** ISP role: only tests that need a physical sample. */
public interface SampleBased {
    String collectSample(Patient patient);
}
