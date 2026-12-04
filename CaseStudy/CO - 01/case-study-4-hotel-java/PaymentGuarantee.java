import java.util.Objects;

public record PaymentGuarantee(Kind kind, String reference, Money prepaid) {
    public enum Kind { CARD_ON_FILE, DEPOSIT, CORPORATE_ACCOUNT }

    public PaymentGuarantee {
        Objects.requireNonNull(kind);
        Objects.requireNonNull(prepaid);
        if (reference == null || reference.isBlank()) throw new IllegalArgumentException("payment reference required");
    }
}
