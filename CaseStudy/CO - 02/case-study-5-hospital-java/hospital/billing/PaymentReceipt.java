package hospital.billing;

import hospital.domain.Money;

public record PaymentReceipt(String method, Money amount, String reference) {}
