class ClothingCreator extends ProductCreator {
    protected Product create(String n) { return new Clothing(n); }
}
