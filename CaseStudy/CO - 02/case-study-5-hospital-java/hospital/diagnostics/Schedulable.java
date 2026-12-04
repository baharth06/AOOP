package hospital.diagnostics;

import java.time.Duration;

/** ISP role: only services that need a booked time slot (a blood test is walk-in). */
public interface Schedulable {
    Duration slotLength();
}
