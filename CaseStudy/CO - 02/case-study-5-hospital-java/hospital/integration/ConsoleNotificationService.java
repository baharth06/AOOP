package hospital.integration;

import java.util.function.Consumer;

public final class ConsoleNotificationService implements NotificationService {
    private final Consumer<String> out;
    public ConsoleNotificationService(Consumer<String> out) { this.out = out; }
    @Override public void send(String to, String message) { out.accept("[SMS -> " + to + "] " + message); }
}
