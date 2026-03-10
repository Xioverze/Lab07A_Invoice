
public class LineItem {
    private Product product;
    private int quantity;

    public LineItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotal() {
        return product.getUnitPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-20s %4d   %8s   %8s",
                product.getName(),
                quantity,
                String.format("$%.2f", product.getUnitPrice()),
                String.format("$%.2f", getTotal()));
    }
}
