package hospital.billing;

import hospital.domain.Billable;
import hospital.domain.Patient;
import hospital.events.BillPaid;
import hospital.events.EventPublisher;
import java.util.List;

/** Coordinates calculation + payment. New payment methods or discounts need no change here (OCP). */
public final class BillingService {
    private final BillCalculator calculator;
    private final PaymentMethodFactory payments;
    private final DiscountPolicy discounts;
    private final EventPublisher events;

    public BillingService(BillCalculator calculator, PaymentMethodFactory payments,
                          DiscountPolicy discounts, EventPublisher events) {
        this.calculator = calculator;
        this.payments = payments;
        this.discounts = discounts;
        this.events = events;
    }

    public Bill preview(Patient patient, List<? extends Billable> items) {
        return calculator.calculate(patient, items, discounts);
    }

    public PaymentReceipt checkout(Patient patient, List<? extends Billable> items, String methodCode) {
        Bill bill = preview(patient, items);
        PaymentReceipt receipt = payments.create(methodCode).pay(bill.total());
        events.publish(new BillPaid(patient.id(), receipt.amount(), receipt.method(), receipt.reference()));
        return receipt;
    }
}
