package hospital.legacy;

public class LegacyXRay implements LegacyMedicalService {
    public void bookSlot() { System.out.println("slot booked"); }
    public void drawBlood() { throw new UnsupportedOperationException("not a lab test"); }
    public void scan() { System.out.println("scanning"); }
    public String report(String id) { return "Imaging report for " + id; }
}
