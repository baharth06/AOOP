package hospital.events;

/** Abstraction that business services depend on (DIP). */
public interface EventPublisher {
    void publish(HospitalEvent event);
}
