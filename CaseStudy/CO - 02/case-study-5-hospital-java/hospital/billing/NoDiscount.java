package hospital.billing;

import hospital.domain.Money;
import hospital.domain.Patient;

public final class NoDiscount implements DiscountPolicy {
    @Override public Money discountFor(Patient patient, Money subtotal) { return Money.ZERO; }
}
