class ElectronicsCreator extends ProductCreator {
    protected Product create(String n) { return new Electronics(n); }
}
