package hospital.registration;

import hospital.domain.ValidationException;

public final class PhoneRule implements RegistrationRule {
    @Override public void check(RegistrationRequest r) {
        if (r.phone() == null || !r.phone().matches("\\d{10}"))
            throw new ValidationException("phone must be 10 digits");
    }
}
