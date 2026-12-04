package hospital.extension;

import hospital.app.HospitalApp;

/** The whole cost of the new payment method + new service: two registration lines. */
public final class HospitalExtensions {
    private HospitalExtensions() {}

    public static void install(HospitalApp app) {
        app.payments().register("UPI", UpiPayment::new);
        app.services().register("ULTRASOUND", UltrasoundScan::new);
    }
}
