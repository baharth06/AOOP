package hospital.domain;

/** Anything the hospital offers and bills for (small, stable base contract). */
public interface MedicalService extends Billable {
    Department department();
}
