package hospital.legacy;

/** Fat interface: every service must implement everything, whether it makes sense or not. */
public interface LegacyMedicalService {
    void bookSlot();
    void drawBlood();
    void scan();
    String report(String patientId);
}
