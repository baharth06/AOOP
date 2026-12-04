package hospital.diagnostics;

import hospital.domain.Department;
import hospital.domain.MedicalService;
import hospital.domain.Money;
import java.time.Duration;

/** A medical service that is not a diagnostic: it only needs the roles that apply to it. */
public final class Consultation implements MedicalService, Schedulable {
    private final Department department;
    private final Money fee;

    public Consultation(Department department, Money fee) {
        this.department = department;
        this.fee = fee;
    }

    @Override public String name() { return "Consultation - " + department.name(); }
    @Override public Department department() { return department; }
    @Override public Money price() { return fee; }
    @Override public Duration slotLength() { return Duration.ofMinutes(20); }
}
