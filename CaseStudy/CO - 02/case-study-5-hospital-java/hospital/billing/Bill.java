package hospital.billing;

import hospital.domain.Money;
import hospital.domain.PatientId;
import java.util.List;

public record Bill(PatientId patientId, List<String> lines, Money subtotal, Money discount, Money total) {}
