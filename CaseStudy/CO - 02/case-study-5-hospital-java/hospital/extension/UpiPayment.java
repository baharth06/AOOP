package hospital.extension;

import hospital.billing.PaymentMethod;
import hospital.billing.PaymentReceipt;
import hospital.domain.Money;
import java.util.concurrent.atomic.AtomicInteger;

/** NEW payment method added later. No existing class was edited to create it. */
public final class UpiPayment implements PaymentMethod {
    private final AtomicInteger seq = new AtomicInteger();
    @Override public String code() { return "UPI"; }
    @Override public PaymentReceipt pay(Money amount) {
        return new PaymentReceipt(code(), amount, "UPI-" + seq.incrementAndGet());
    }
}
