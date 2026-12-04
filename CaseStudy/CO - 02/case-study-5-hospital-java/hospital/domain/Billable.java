package hospital.domain;

/** Minimal role needed by billing: something with a name and a price. */
public interface Billable {
    String name();
    Money price();
}
