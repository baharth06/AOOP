package hospital.diagnostics;

import hospital.domain.MedicalService;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

/** Factory + registry for services. A new service registers itself; nothing existing changes. */
public final class MedicalServiceFactory {
    private final Map<String, Supplier<MedicalService>> creators = new TreeMap<>();

    public MedicalServiceFactory register(String code, Supplier<MedicalService> creator) {
        creators.put(code.toUpperCase(), creator);
        return this;
    }

    public MedicalService create(String code) {
        Supplier<MedicalService> c = code == null ? null : creators.get(code.toUpperCase());
        if (c == null) throw new IllegalArgumentException("Unknown medical service: " + code);
        return c.get();
    }

    public Set<String> codes() { return creators.keySet(); }
}
