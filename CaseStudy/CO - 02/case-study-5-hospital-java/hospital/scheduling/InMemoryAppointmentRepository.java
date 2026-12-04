package hospital.scheduling;

import hospital.domain.Appointment;
import java.util.ArrayList;
import java.util.List;

public final class InMemoryAppointmentRepository implements AppointmentRepository {
    private final List<Appointment> all = new ArrayList<>();
    @Override public void save(Appointment a) { all.add(a); }
    @Override public List<Appointment> findByResource(String resource) {
        return all.stream().filter(a -> a.resource().equals(resource)).toList();
    }
}
