import java.util.ArrayList;

public class Invoice {
    private String customerAddress;
    private ArrayList<LineItem> items;

    private static final String DIVIDER =
            "------------------------------------------------------------";

    public Invoice(String customerAddress) {
        this.customerAddress = customerAddress;
        this.items = new ArrayList<>();
    }

    public void addItem(LineItem item) {
        items.add(item);
    }

    public double getTotal() {
        double total = 0;
        for (LineItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("                    INVOICE\n\n");
        sb.append(customerAddress).append("\n");
        sb.append(DIVIDER).append("\n");
        sb.append(String.format("%-20s %4s   %8s   %8s%n",
                "Item", "Qty", "Price", "Total"));
        sb.append(DIVIDER).append("\n");
        for (LineItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        sb.append(DIVIDER).append("\n");
        sb.append(String.format("AMOUNT DUE:  $%.2f%n", getTotal()));
        return sb.toString();
    }
}
