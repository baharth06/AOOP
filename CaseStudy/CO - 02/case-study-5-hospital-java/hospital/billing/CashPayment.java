package hospital.billing;

import hospital.domain.Money;
import java.util.concurrent.atomic.AtomicInteger;

public final class CashPayment implements PaymentMethod {
    private final AtomicInteger seq = new AtomicInteger();
    @Override public String code() { return "CASH"; }
    @Override public PaymentReceipt pay(Money amount) {
        return new PaymentReceipt(code(), amount, "CASH-" + seq.incrementAndGet());
    }
}
