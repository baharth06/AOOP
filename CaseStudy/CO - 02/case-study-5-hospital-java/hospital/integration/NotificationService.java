package hospital.integration;

/** Port: how the hospital notifies people (SMS, e-mail, push...). */
public interface NotificationService {
    void send(String to, String message);
}
