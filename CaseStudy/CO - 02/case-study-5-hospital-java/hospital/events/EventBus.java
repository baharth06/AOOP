package hospital.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Subject of the Observer pattern. A failing listener never breaks the publisher or other listeners. */
public final class EventBus implements EventPublisher {
    private final List<EventListener<? extends HospitalEvent>> listeners = new ArrayList<>();
    private final Consumer<String> errorLog;

    public EventBus(Consumer<String> errorLog) { this.errorLog = errorLog; }

    public void subscribe(EventListener<? extends HospitalEvent> listener) { listeners.add(listener); }

    @Override public void publish(HospitalEvent event) {
        for (EventListener<? extends HospitalEvent> l : listeners) deliver(l, event);
    }

    private <E extends HospitalEvent> void deliver(EventListener<E> l, HospitalEvent event) {
        if (!l.eventType().isInstance(event)) return;
        try {
            l.handle(l.eventType().cast(event));
        } catch (RuntimeException ex) {
            errorLog.accept("listener " + l.getClass().getSimpleName() + " failed: " + ex.getMessage());
        }
    }
}
