package hospital.legacy;

import java.util.ArrayList;
import java.util.List;

/**
 * THE "BEFORE": one class that registers, bills, reports, notifies, stores and calls external systems.
 * Kept deliberately as the problem statement describes it. Do not copy this style.
 */
public class LegacyHospitalSystem {
    private final List<String> patientTable = new ArrayList<>();   // shared mutable state
    private int nextId = 1;

    // ---- registration: type flags + validation + persistence + SMS + external sync, all inline ----
    public String registerPatient(String type, String name, int age, String phone, String insuranceNo) {
        if (type.equals("OPD")) {
            if (name == null || name.isEmpty()) throw new RuntimeException("bad name");
        } else if (type.equals("IPD")) {
            if (name == null || name.isEmpty()) throw new RuntimeException("bad name");
            if (age < 0) throw new RuntimeException("bad age");
        } else if (type.equals("EMERGENCY")) {
            // no validation, register first
        } else if (type.equals("INSURED")) {
            if (insuranceNo == null) throw new RuntimeException("insurance needed");
        } else {
            throw new RuntimeException("unknown type " + type);
        }
        String id = "P" + (nextId++);
        patientTable.add(id + "|" + name + "|" + age + "|" + type);          // persistence inline
        System.out.println("[SMS] hello " + name + " to " + phone);           // notification inline
        System.out.println("[EXTERNAL] upload " + id);                         // integration inline
        return id;
    }

    // ---- billing: money as double, payment + discount chosen by string flags ----
    public double bill(String patientType, int age, String paymentMethod, double[] charges) {
        double total = 0;
        for (double c : charges) total += c;
        if (age >= 60) total = total * 0.90;
        if (patientType.equals("EMERGENCY")) total = total * 1.10;
        if (paymentMethod.equals("CASH")) {
            System.out.println("cash received " + total);
        } else if (paymentMethod.equals("CARD")) {
            System.out.println("card swiped " + total);
        } else if (paymentMethod.equals("INSURANCE")) {
            if (total > 50000) throw new RuntimeException("claim too large");
            System.out.println("insurer API called " + total);
        } else {
            throw new RuntimeException("unknown payment " + paymentMethod);
        }
        System.out.println("[SMS] payment received");
        return total;
    }

    // ---- reports: one branch per department ----
    public String report(String department, String patientId) {
        if (department.equals("CARDIOLOGY")) {
            return "ECG report for " + patientId;
        } else if (department.equals("RADIOLOGY")) {
            return "Imaging report for " + patientId;
        } else if (department.equals("PATHOLOGY")) {
            return "Lab report for " + patientId;
        } else {
            throw new RuntimeException("unknown department " + department);
        }
    }

    // ---- diagnostics through one fat interface ----
    public String runService(LegacyMedicalService s, String patientId) {
        s.bookSlot();
        s.drawBlood();
        s.scan();
        return s.report(patientId);
    }
}
