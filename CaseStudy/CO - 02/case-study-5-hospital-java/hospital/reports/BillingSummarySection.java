package hospital.reports;

public final class BillingSummarySection implements ReportSection {
    @Override public String title() { return "Billing"; }
    @Override public String render(ReportContext c) {
        return "subtotal " + c.bill().subtotal() + ", discount " + c.bill().discount() + ", total " + c.bill().total();
    }
}
