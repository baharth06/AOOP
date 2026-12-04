package hospital.billing;

import hospital.domain.Billable;
import hospital.domain.Money;
import hospital.domain.Patient;
import java.util.ArrayList;
import java.util.List;

/** SRP: only calculates a bill. Knows nothing about payment, storage or notification. */
public final class BillCalculator {
    public Bill calculate(Patient patient, List<? extends Billable> items, DiscountPolicy discounts) {
        Money subtotal = Money.ZERO;
        List<String> lines = new ArrayList<>();
        for (Billable b : items) {
            subtotal = subtotal.plus(b.price());
            lines.add(b.name() + " : " + b.price());
        }
        Money discount = discounts.discountFor(patient, subtotal);
        return new Bill(patient.id(), List.copyOf(lines), subtotal, discount, subtotal.minus(discount));
    }
}
