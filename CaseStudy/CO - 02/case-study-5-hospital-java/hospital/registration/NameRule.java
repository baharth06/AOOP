package hospital.registration;

import hospital.domain.ValidationException;

public final class NameRule implements RegistrationRule {
    @Override public void check(RegistrationRequest r) {
        if (r.name() == null || r.name().isBlank()) throw new ValidationException("name is required");
    }
}
