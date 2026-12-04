package hospital.scheduling;

import hospital.domain.Appointment;
import java.util.List;

public interface AppointmentRepository {
    void save(Appointment appointment);
    List<Appointment> findByResource(String resource);
}
