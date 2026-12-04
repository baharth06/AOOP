package hospital.events;

import java.util.function.Consumer;

/** Observer. Subscribe to one event type; HospitalEvent.class receives everything. */
public interface EventListener<E extends HospitalEvent> {
    Class<E> eventType();

    void handle(E event);

    static <E extends HospitalEvent> EventListener<E> of(Class<E> type, Consumer<? super E> handler) {
        return new EventListener<>() {
            @Override public Class<E> eventType() { return type; }
            @Override public void handle(E event) { handler.accept(event); }
        };
    }
}
