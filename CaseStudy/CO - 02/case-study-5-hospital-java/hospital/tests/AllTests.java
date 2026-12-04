package hospital.tests;

import hospital.app.HospitalApp;
import hospital.billing.*;
import hospital.diagnostics.*;
import hospital.domain.*;
import hospital.events.*;
import hospital.extension.HospitalExtensions;
import hospital.extension.UltrasoundScan;
import hospital.registration.*;
import hospital.reports.*;
import hospital.scheduling.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Dependency-free test runner: `java -cp out hospital.tests.AllTests` (exit code 1 on failure). */
public final class AllTests {
    private static int passed, failed;

    private interface Check { void run() throws Exception; }

    private static void test(String name, Check c) {
        try { c.run(); passed++; System.out.println("PASS  " + name); }
        catch (Throwable t) { failed++; System.out.println("FAIL  " + name + " -> " + t); }
    }

    private static void require(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); }

    private static <T extends Throwable> void expect(Class<T> type, Runnable r) {
        try { r.run(); }
        catch (Throwable t) { if (type.isInstance(t)) return; throw new AssertionError("expected " + type.getSimpleName() + " but got " + t); }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static final Patient ASHA = new Patient(new PatientId("P1"), "Asha", 67, "9876543210");
    private static final Patient RAVI = new Patient(new PatientId("P2"), "Ravi", 30, "9123456780");

    /** Hand-written fakes: possible only because services depend on interfaces (DIP). */
    private static final class FakeRepo implements PatientRepository {
        final List<Patient> saved = new ArrayList<>();
        public void save(Patient p) { saved.add(p); }
        public Optional<Patient> findById(PatientId id) { return saved.stream().filter(p -> p.id().equals(id)).findFirst(); }
        public int count() { return saved.size(); }
    }
    private static final class RecordingPublisher implements EventPublisher {
        final List<HospitalEvent> events = new ArrayList<>();
        public void publish(HospitalEvent e) { events.add(e); }
    }

    public static void main(String[] args) {
        // ---- Money ----
        test("Money rounds HALF_EVEN to 2 decimals", () -> {
            require(new Money(new java.math.BigDecimal("0.125")).toString().equals("INR 0.12"), "0.125 -> 0.12");
            require(new Money(new java.math.BigDecimal("0.135")).toString().equals("INR 0.14"), "0.135 -> 0.14");
        });
        test("Money rejects negatives", () -> expect(IllegalArgumentException.class, () -> Money.of("-1")));
        test("Money exact: 0.10 + 0.20 = 0.30", () -> require(Money.of("0.10").plus(Money.of("0.20")).equals(Money.of("0.30")), "exact"));

        // ---- Registration: SRP / OCP / DIP ----
        test("Registration saves and publishes with fakes only", () -> {
            FakeRepo repo = new FakeRepo(); RecordingPublisher pub = new RecordingPublisher();
            RegistrationService s = new RegistrationService(List.of(new NameRule()), repo, new SequentialPatientIdGenerator(), pub);
            Patient p = s.register(new RegistrationRequest("  Meena ", 40, "9999999999"));
            require(repo.count() == 1 && p.name().equals("Meena"), "saved + trimmed");
            require(pub.events.size() == 1 && pub.events.get(0) instanceof PatientRegistered, "event published");
        });
        test("Default rules reject bad name, age, phone", () -> {
            RegistrationService s = HospitalApp.create(x -> {}).registration();
            expect(ValidationException.class, () -> s.register(new RegistrationRequest("", 30, "9999999999")));
            expect(ValidationException.class, () -> s.register(new RegistrationRequest("A", 200, "9999999999")));
            expect(ValidationException.class, () -> s.register(new RegistrationRequest("A", 30, "12")));
        });
        test("OCP: a new rule is added without editing RegistrationService", () -> {
            RegistrationRule noMinors = r -> { if (r.age() < 18) throw new ValidationException("adults only"); };
            RegistrationService s = new RegistrationService(List.of(new NameRule(), noMinors), new FakeRepo(),
                    new SequentialPatientIdGenerator(), new RecordingPublisher());
            expect(ValidationException.class, () -> s.register(new RegistrationRequest("Kid", 10, "9999999999")));
        });
        test("Failed validation saves nothing and publishes nothing", () -> {
            FakeRepo repo = new FakeRepo(); RecordingPublisher pub = new RecordingPublisher();
            RegistrationService s = new RegistrationService(List.of(new NameRule()), repo, new SequentialPatientIdGenerator(), pub);
            expect(ValidationException.class, () -> s.register(new RegistrationRequest("", 30, "9999999999")));
            require(repo.count() == 0 && pub.events.isEmpty(), "no side effects");
        });

        // ---- Billing: SRP / OCP / Strategy / Factory ----
        test("BillCalculator: senior gets 10% off, others none", () -> {
            List<Billable> items = List.of(new BloodTest(), new XRay());
            Bill senior = new BillCalculator().calculate(ASHA, items, new SeniorCitizenDiscount());
            Bill adult = new BillCalculator().calculate(RAVI, items, new SeniorCitizenDiscount());
            require(senior.subtotal().equals(Money.of("1300")) && senior.total().equals(Money.of("1170")), "senior total");
            require(adult.discount().equals(Money.ZERO) && adult.total().equals(Money.of("1300")), "adult total");
        });
        test("PaymentMethodFactory is case-insensitive and rejects unknown codes", () -> {
            PaymentMethodFactory f = HospitalApp.create(x -> {}).payments();
            require(f.create("cash").code().equals("CASH"), "cash");
            expect(UnknownPaymentMethodException.class, () -> f.create("BITCOIN"));
            expect(UnknownPaymentMethodException.class, () -> f.create(null));
        });
        test("LSP: every PaymentMethod honours the same contract (incl. zero amount)", () -> {
            List<PaymentMethod> all = List.of(new CashPayment(), new CardPayment(),
                    new InsurancePayment(Money.of("100")), new hospital.extension.UpiPayment());
            for (PaymentMethod m : all) {
                PaymentReceipt r = m.pay(Money.of("50"));
                require(r != null && r.amount().equals(Money.of("50")) && r.method().equals(m.code()), m.code());
                require(m.pay(Money.ZERO).amount().equals(Money.ZERO), m.code() + " zero");
            }
        });
        test("Insurance declines over limit with the contracted exception", () ->
                expect(PaymentDeclinedException.class, () -> new InsurancePayment(Money.of("100")).pay(Money.of("101"))));
        test("Checkout charges the discounted total and publishes BillPaid", () -> {
            RecordingPublisher pub = new RecordingPublisher();
            PaymentMethodFactory f = new PaymentMethodFactory().register("CASH", CashPayment::new);
            BillingService b = new BillingService(new BillCalculator(), f, new SeniorCitizenDiscount(), pub);
            PaymentReceipt r = b.checkout(ASHA, List.of(new MriScan()), "CASH");
            require(r.amount().equals(Money.of("5400")), "6000 less 10%");
            require(pub.events.size() == 1 && pub.events.get(0) instanceof BillPaid, "BillPaid");
        });
        test("Failed payment publishes no BillPaid", () -> {
            RecordingPublisher pub = new RecordingPublisher();
            PaymentMethodFactory f = new PaymentMethodFactory().register("INSURANCE", () -> new InsurancePayment(Money.of("10")));
            BillingService b = new BillingService(new BillCalculator(), f, new NoDiscount(), pub);
            expect(PaymentDeclinedException.class, () -> b.checkout(RAVI, List.of(new MriScan()), "INSURANCE"));
            require(pub.events.isEmpty(), "no event on failure");
        });

        // ---- Diagnostics: LSP / ISP ----
        test("LSP: any Diagnostic can replace another (incl. the new Ultrasound)", () -> {
            List<Diagnostic> all = List.of(new BloodTest(), new XRay(), new MriScan(), new UltrasoundScan());
            for (Diagnostic d : all) {
                DiagnosticResult r = d.perform(ASHA);
                require(r != null && r.patientId().equals(ASHA.id()), d.name() + " result");
                require(!d.name().isBlank() && d.price().compareTo(Money.ZERO) >= 0, d.name() + " metadata");
            }
        });
        test("ISP: BloodTest carries no imaging or scheduling methods; imaging tests carry no sampling", () -> {
            Object b = new BloodTest();
            require(!(b instanceof ImagingBased) && !(b instanceof Schedulable), "blood test minimal");
            Object mri = new MriScan();
            require(!(mri instanceof SampleBased), "mri has no sample role");
            require(new LabWorkflow().run(new BloodTest(), ASHA).service().equals("Blood Test"), "lab workflow");
            require(new RadiologyWorkflow().run(new XRay(), ASHA).service().equals("X-Ray"), "radiology workflow");
        });
        test("Factory creates registered services, rejects unknown", () -> {
            MedicalServiceFactory f = HospitalApp.create(x -> {}).services();
            require(f.create("mri").name().equals("MRI Scan"), "mri");
            expect(IllegalArgumentException.class, () -> f.create("PET"));
        });

        // ---- Scheduling ----
        test("Appointments: overlap rejected, back-to-back and other resources allowed", () -> {
            AppointmentService s = new AppointmentService(new InMemoryAppointmentRepository(), new RecordingPublisher());
            LocalDateTime t = LocalDateTime.of(2026, 12, 10, 10, 0);
            s.book(ASHA, new MriScan(), t);
            expect(SlotUnavailableException.class, () -> s.book(RAVI, new MriScan(), t.plusMinutes(30)));
            s.book(RAVI, new MriScan(), t.plusMinutes(45));   // starts exactly when the first ends
            s.book(RAVI, new XRay(), t);                       // different resource
            require(true, "ok");
        });
        test("Failed booking publishes no AppointmentBooked", () -> {
            RecordingPublisher pub = new RecordingPublisher();
            AppointmentService s = new AppointmentService(new InMemoryAppointmentRepository(), pub);
            LocalDateTime t = LocalDateTime.of(2026, 12, 10, 10, 0);
            s.book(ASHA, new XRay(), t);
            expect(SlotUnavailableException.class, () -> s.book(RAVI, new XRay(), t));
            require(pub.events.size() == 1, "only the successful booking");
        });

        // ---- Observer ----
        test("EventBus: delivers by type, wildcard listener gets all", () -> {
            List<String> log = new ArrayList<>();
            EventBus bus = new EventBus(log::add);
            List<String> regs = new ArrayList<>(), all = new ArrayList<>();
            bus.subscribe(EventListener.of(PatientRegistered.class, e -> regs.add(e.patient().name())));
            bus.subscribe(EventListener.of(HospitalEvent.class, e -> all.add(e.getClass().getSimpleName())));
            bus.publish(new PatientRegistered(ASHA));
            bus.publish(new ReportGenerated(ASHA.id(), 3));
            require(regs.size() == 1 && all.size() == 2, "type filtering");
        });
        test("EventBus: a failing listener does not stop others or the publisher", () -> {
            List<String> errors = new ArrayList<>(), seen = new ArrayList<>();
            EventBus bus = new EventBus(errors::add);
            bus.subscribe(EventListener.of(PatientRegistered.class, e -> { throw new IllegalStateException("boom"); }));
            bus.subscribe(EventListener.of(PatientRegistered.class, e -> seen.add("ok")));
            bus.publish(new PatientRegistered(ASHA));
            require(seen.size() == 1 && errors.size() == 1, "isolated");
        });

        // ---- Reports ----
        test("OCP: a department adds a report section without editing the generator", () -> {
            ReportSection cardio = new ReportSection() {
                public String title() { return "Cardiology"; }
                public String render(ReportContext c) { return "ECG normal"; }
            };
            RecordingPublisher pub = new RecordingPublisher();
            MedicalReportGenerator g = new MedicalReportGenerator(
                    List.of(new PatientDetailsSection(), new BillingSummarySection(), cardio), pub);
            Bill bill = new BillCalculator().calculate(ASHA, List.of(new XRay()), new NoDiscount());
            String text = g.generate(new ReportContext(ASHA, List.of(), bill));
            require(text.contains("Cardiology: ECG normal") && text.contains("Asha"), "sections rendered");
            require(pub.events.get(0) instanceof ReportGenerated, "event");
        });

        // ---- Extension: new service + new payment, no existing class edited ----
        test("Extension: Ultrasound + UPI work end to end after two registrations", () -> {
            List<String> out = new ArrayList<>();
            HospitalApp app = HospitalApp.create(out::add);
            HospitalExtensions.install(app);
            Patient p = app.registration().register(new RegistrationRequest("Ravi", 30, "9123456780"));
            List<Billable> items = List.of(app.services().create("ULTRASOUND"));
            PaymentReceipt r = app.billing().checkout(p, items, "UPI");
            require(r.amount().equals(Money.of("1500")) && r.method().equals("UPI"), "paid via UPI");
            app.appointments().book(p, new UltrasoundScan(), LocalDateTime.of(2026, 12, 12, 9, 0));
            require(out.stream().anyMatch(s -> s.contains("Ultrasound")), "reminder sent");
        });

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
