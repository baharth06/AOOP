package hospital.billing;

import hospital.domain.Money;
import java.util.concurrent.atomic.AtomicInteger;

/** Declines claims above its limit - a refusal the PaymentMethod contract explicitly allows. */
public final class InsurancePayment implements PaymentMethod {
    private final Money claimLimit;
    private final AtomicInteger seq = new AtomicInteger();

    public InsurancePayment(Money claimLimit) { this.claimLimit = claimLimit; }

    @Override public String code() { return "INSURANCE"; }

    @Override public PaymentReceipt pay(Money amount) {
        if (amount.isGreaterThan(claimLimit))
            throw new PaymentDeclinedException("claim " + amount + " exceeds limit " + claimLimit);
        return new PaymentReceipt(code(), amount, "CLAIM-" + seq.incrementAndGet());
    }
}
