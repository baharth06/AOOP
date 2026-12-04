package waypoint.model;

/** Raised when arithmetic combines different currencies. */
public final class CurrencyMismatch extends IllegalArgumentException {
    public CurrencyMismatch(Currency left, Currency right) {
        super("Cannot combine " + left + " and " + right);
    }
}
