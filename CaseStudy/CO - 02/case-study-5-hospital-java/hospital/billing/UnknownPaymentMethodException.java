package hospital.billing;

public class UnknownPaymentMethodException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public UnknownPaymentMethodException(String code) { super("Unknown payment method: " + code); }
}
