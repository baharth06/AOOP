package hospital.legacy;

public class LegacyBloodTest implements LegacyMedicalService {
    public void bookSlot() { throw new UnsupportedOperationException("walk-in only"); }   // LSP + ISP violation
    public void drawBlood() { System.out.println("drawing blood"); }
    public void scan() { throw new UnsupportedOperationException("not an imaging test"); }
    public String report(String id) { return "Lab report for " + id; }
}
