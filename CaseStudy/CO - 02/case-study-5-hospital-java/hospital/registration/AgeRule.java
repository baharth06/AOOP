package hospital.registration;

import hospital.domain.ValidationException;

public final class AgeRule implements RegistrationRule {
    @Override public void check(RegistrationRequest r) {
        if (r.age() < 0 || r.age() > 130) throw new ValidationException("age must be between 0 and 130");
    }
}
