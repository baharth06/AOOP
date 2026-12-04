package hospital.billing;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

/** Factory + registry: callers ask for a code and never name a concrete class. */
public final class PaymentMethodFactory {
    private final Map<String, Supplier<PaymentMethod>> creators = new TreeMap<>();

    public PaymentMethodFactory register(String code, Supplier<PaymentMethod> creator) {
        creators.put(code.toUpperCase(), creator);
        return this;
    }

    public PaymentMethod create(String code) {
        Supplier<PaymentMethod> c = code == null ? null : creators.get(code.toUpperCase());
        if (c == null) throw new UnknownPaymentMethodException(code);
        return c.get();
    }

    public Set<String> supported() { return creators.keySet(); }
}
