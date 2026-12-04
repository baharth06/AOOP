package hospital.billing;

import hospital.domain.Money;
import hospital.domain.Patient;

/** Strategy for discounts. Must never return more than the subtotal. */
public interface DiscountPolicy {
    Money discountFor(Patient patient, Money subtotal);
}
