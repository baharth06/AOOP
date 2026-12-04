package hospital.legacy;

public final class LegacyDemo {
    public static void main(String[] args) {
        LegacyHospitalSystem sys = new LegacyHospitalSystem();
        String id = sys.registerPatient("OPD", "Asha Rao", 67, "9876543210", null);
        System.out.println("billed " + sys.bill("OPD", 67, "CARD", new double[]{500, 6000}));
        System.out.println(sys.report("PATHOLOGY", id));
        // Substituting one service for another breaks the caller:
        try { sys.runService(new LegacyBloodTest(), id); }
        catch (UnsupportedOperationException e) { System.out.println("LSP violation: " + e.getMessage()); }
        try { sys.runService(new LegacyXRay(), id); }
        catch (UnsupportedOperationException e) { System.out.println("LSP violation: " + e.getMessage()); }
        // double arithmetic leaks into money:
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2));
    }
}
