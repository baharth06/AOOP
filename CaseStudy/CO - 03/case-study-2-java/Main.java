public class Main {                                 // composition root
    public static void main(String[] args) {
        // Factory Method
        Product laptop = new ElectronicsCreator().list("Laptop");
        Product shirt = new ClothingCreator().list("Shirt");
        System.out.println(laptop.category() + ", " + shirt.category());

        // Abstract Factory + Builder + Dependency Injection
        place(new IndiaCheckout(), "ORD-1", new PercentDiscount(10));
        place(new GlobalCheckout(), "ORD-2", new NoDiscount());

        // Composition: any payment with any delivery
        Order cod = new Order.Builder("ORD-3", 50000)
                .payment(new CashOnDelivery()).delivery(new StorePickup()).build();
        Invoice invoice = paise -> "Invoice: " + paise;
        System.out.println(new CheckoutService(invoice).place(cod));
        System.out.println(new SameDayDelivery().schedule("ORD-4"));

        // ISP: only refundable payments offer refund()
        new UpiPayment().refund("TXN-1", 90000);
        new CardPayment().refund("TXN-2", 100000);
    }

    private static void place(CheckoutFactory f, String id, DiscountPolicy discount) {
        Order order = new Order.Builder(id, 100000)
                .payment(f.payment()).delivery(f.delivery())
                .discount(discount).build();
        System.out.println(new CheckoutService(f.invoice()).place(order));
    }
}
