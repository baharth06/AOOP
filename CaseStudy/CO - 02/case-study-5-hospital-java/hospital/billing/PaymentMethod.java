package hospital.billing;

import hospital.domain.Money;

/**
 * Strategy. Contract shared by every implementation (needed for LSP):
 * accepts any non-negative amount, returns a non-null receipt for exactly that amount,
 * and signals a refusal only with PaymentDeclinedException.
 */
public interface PaymentMethod {
    String code();
    PaymentReceipt pay(Money amount);
}
