package hospital.integration;

import hospital.domain.Patient;
import java.util.function.Consumer;

/** Stand-in adapter; a real one would translate Patient to the external system's format and call its API. */
public final class LoggingHealthRecordGateway implements ExternalHealthRecordGateway {
    private final Consumer<String> out;
    public LoggingHealthRecordGateway(Consumer<String> out) { this.out = out; }
    @Override public void upload(Patient p) { out.accept("[EXTERNAL] record synced for " + p.id().value()); }
}
