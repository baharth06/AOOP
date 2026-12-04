package hospital.billing;

import hospital.domain.Money;
import hospital.domain.Patient;

public final class SeniorCitizenDiscount implements DiscountPolicy {
    @Override public Money discountFor(Patient patient, Money subtotal) {
        return patient.age() >= 60 ? subtotal.percent(10) : Money.ZERO;
    }
}
