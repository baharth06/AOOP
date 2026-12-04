package hospital.scheduling;

public class SlotUnavailableException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public SlotUnavailableException(String message) { super(message); }
}
