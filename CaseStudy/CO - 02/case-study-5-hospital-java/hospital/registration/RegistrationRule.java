package hospital.registration;

/** OCP extension point: a new validation rule is a new class, RegistrationService is never edited. */
public interface RegistrationRule {
    /** @throws hospital.domain.ValidationException when the request breaks the rule */
    void check(RegistrationRequest request);
}
