package hospital.app;

import hospital.billing.PaymentReceipt;
import hospital.diagnostics.BloodTest;
import hospital.diagnostics.DiagnosticResult;
import hospital.diagnostics.LabWorkflow;
import hospital.diagnostics.MriScan;
import hospital.diagnostics.RadiologyWorkflow;
import hospital.domain.Appointment;
import hospital.domain.Billable;
import hospital.domain.Patient;
import hospital.extension.HospitalExtensions;
import hospital.extension.UltrasoundScan;
import hospital.registration.RegistrationRequest;
import hospital.reports.ReportContext;
import java.time.LocalDateTime;
import java.util.List;

public final class Main {
    public static void main(String[] args) {
        HospitalApp app = HospitalApp.create(System.out::println);

        System.out.println("== 1. Register patient ==");
        Patient asha = app.registration().register(new RegistrationRequest("Asha Rao", 67, "9876543210"));

        System.out.println("\n== 2. Book MRI ==");
        Appointment appt = app.appointments().book(asha, new MriScan(), LocalDateTime.of(2026, 12, 10, 10, 0));
        System.out.println("Booked " + appt.id() + " " + appt.start() + " to " + appt.end());

        System.out.println("\n== 3. Run diagnostics ==");
        DiagnosticResult blood = new LabWorkflow().run(new BloodTest(), asha);
        DiagnosticResult mri = new RadiologyWorkflow().run(new MriScan(), asha);
        System.out.println(blood.service() + " -> " + blood.summary());
        System.out.println(mri.service() + " -> " + mri.summary());

        System.out.println("\n== 4. Bill and pay (senior discount, CARD) ==");
        List<Billable> items = List.of(app.services().create("BLOOD"), app.services().create("MRI"),
                app.services().create("CARDIO"));
        System.out.println(app.billing().preview(asha, items));
        PaymentReceipt receipt = app.billing().checkout(asha, items, "CARD");
        System.out.println("Paid " + receipt.amount() + " ref " + receipt.reference());

        System.out.println("\n== 5. Medical report ==");
        System.out.print(app.reports().generate(new ReportContext(asha, List.of(blood, mri), app.billing().preview(asha, items))));

        System.out.println("\n== 6. Add a NEW service (Ultrasound) and NEW payment (UPI) ==");
        HospitalExtensions.install(app);
        List<Billable> more = List.of(app.services().create("ULTRASOUND"));
        PaymentReceipt upi = app.billing().checkout(asha, more, "UPI");
        System.out.println("Paid " + upi.amount() + " via " + upi.method() + " ref " + upi.reference());
        app.appointments().book(asha, new UltrasoundScan(), LocalDateTime.of(2026, 12, 11, 9, 0));

        System.out.println("\n== 7. Failure paths ==");
        try { app.registration().register(new RegistrationRequest(" ", 30, "123")); }
        catch (RuntimeException e) { System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage()); }
        try { app.billing().checkout(asha, items, "BITCOIN"); }
        catch (RuntimeException e) { System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage()); }
    }
}
