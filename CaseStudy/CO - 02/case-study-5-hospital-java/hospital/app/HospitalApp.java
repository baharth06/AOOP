package hospital.app;

import hospital.billing.BillCalculator;
import hospital.billing.BillingService;
import hospital.billing.CardPayment;
import hospital.billing.CashPayment;
import hospital.billing.InsurancePayment;
import hospital.billing.PaymentMethodFactory;
import hospital.billing.SeniorCitizenDiscount;
import hospital.diagnostics.BloodTest;
import hospital.diagnostics.Consultation;
import hospital.diagnostics.MedicalServiceFactory;
import hospital.diagnostics.MriScan;
import hospital.diagnostics.XRay;
import hospital.domain.Department;
import hospital.domain.Money;
import hospital.events.EventBus;
import hospital.integration.AppointmentReminderListener;
import hospital.integration.AuditLogListener;
import hospital.integration.ConsoleNotificationService;
import hospital.integration.ExternalRecordSyncListener;
import hospital.integration.LoggingHealthRecordGateway;
import hospital.integration.NotificationService;
import hospital.integration.WelcomeSmsListener;
import hospital.registration.AgeRule;
import hospital.registration.InMemoryPatientRepository;
import hospital.registration.NameRule;
import hospital.registration.PhoneRule;
import hospital.registration.RegistrationService;
import hospital.registration.SequentialPatientIdGenerator;
import hospital.reports.BillingSummarySection;
import hospital.reports.DiagnosticResultsSection;
import hospital.reports.MedicalReportGenerator;
import hospital.reports.PatientDetailsSection;
import hospital.scheduling.AppointmentService;
import hospital.scheduling.InMemoryAppointmentRepository;
import java.util.List;
import java.util.function.Consumer;

/**
 * Composition root: the ONLY place that names concrete classes and wires them together.
 * Every other class depends on interfaces handed to it (Dependency Inversion).
 */
public record HospitalApp(EventBus bus, RegistrationService registration, BillingService billing,
                          PaymentMethodFactory payments, MedicalServiceFactory services,
                          AppointmentService appointments, MedicalReportGenerator reports) {

    public static HospitalApp create(Consumer<String> out) {
        EventBus bus = new EventBus(out);
        NotificationService notifier = new ConsoleNotificationService(out);
        bus.subscribe(new WelcomeSmsListener(notifier));
        bus.subscribe(new ExternalRecordSyncListener(new LoggingHealthRecordGateway(out)));
        bus.subscribe(new AppointmentReminderListener(notifier));
        bus.subscribe(new AuditLogListener(out));

        RegistrationService registration = new RegistrationService(
                List.of(new NameRule(), new AgeRule(), new PhoneRule()),
                new InMemoryPatientRepository(), new SequentialPatientIdGenerator(), bus);

        PaymentMethodFactory payments = new PaymentMethodFactory()
                .register("CASH", CashPayment::new)
                .register("CARD", CardPayment::new)
                .register("INSURANCE", () -> new InsurancePayment(Money.of("50000")));

        MedicalServiceFactory services = new MedicalServiceFactory()
                .register("BLOOD", BloodTest::new)
                .register("XRAY", XRay::new)
                .register("MRI", MriScan::new)
                .register("CARDIO", () -> new Consultation(new Department("CARD", "Cardiology"), Money.of("700")));

        BillingService billing = new BillingService(new BillCalculator(), payments, new SeniorCitizenDiscount(), bus);
        AppointmentService appointments = new AppointmentService(new InMemoryAppointmentRepository(), bus);
        MedicalReportGenerator reports = new MedicalReportGenerator(
                List.of(new PatientDetailsSection(), new DiagnosticResultsSection(), new BillingSummarySection()), bus);

        return new HospitalApp(bus, registration, billing, payments, services, appointments, reports);
    }
}
