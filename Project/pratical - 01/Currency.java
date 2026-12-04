package waypoint.model;

/** Currency used by the exact-money value object. */
public enum Currency {
    INR("₹"), USD("$");

    private final String symbol;
    Currency(String symbol) { this.symbol = symbol; }
    public String symbol() { return symbol; }
}
