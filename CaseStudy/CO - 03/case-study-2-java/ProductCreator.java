abstract class ProductCreator {
    protected abstract Product create(String name);        // factory method
    public Product list(String name) {                     // shared workflow
        if (name.isBlank()) throw new IllegalArgumentException();
        return create(name);
    }
}
