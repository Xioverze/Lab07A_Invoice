import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;

public class InvoiceApp extends JFrame {

    // ── UI components ─────────────────────────────────────────────
    private JTextArea  addressArea;
    private JTextField productNameField;
    private JTextField unitPriceField;
    private JTextField quantityField;
    private JTextArea  outputArea;
    private JLabel     itemCountLabel;

    // ── Live data (kept at app level to survive multiple "Add Item" calls) ──
    private final ArrayList<LineItem> lineItems = new ArrayList<>();

    // ── Design constants ──────────────────────────────────────────
    private static final Color NAVY    = new Color( 46,  64,  87);
    private static final Color TEAL    = new Color( 26, 107, 138);
    private static final Color SNOW    = new Color(245, 248, 252);
    private static final Color RED_BTN = new Color(180,  55,  55);

    // ─────────────────────────────────────────────────────────────
    public InvoiceApp() {
        super("Lab07A — Invoice Application");
        buildUI();
    }

    // ─────────────────────────────────────────────────────────────
    private void buildUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 680);
        setMinimumSize(new Dimension(700, 580));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(SNOW);

        // Title bar
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleBar.setBackground(NAVY);
        titleBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel titleLbl = new JLabel("INVOICE APPLICATION");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 22));
        titleLbl.setForeground(Color.WHITE);
        titleBar.add(titleLbl);

        // Form panel (top)
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(SNOW);
        form.setBorder(BorderFactory.createEmptyBorder(16, 22, 10, 22));

        // -- Address block --
        form.add(sectionLabel("Customer Address"));
        addressArea = new JTextArea(3, 50);
        addressArea.setFont(new Font("Arial", Font.PLAIN, 13));
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setText("Sam's Small Appliances\n100 Main Street\nAnytown, CA 98765");
        JScrollPane addrScroll = new JScrollPane(addressArea);
        addrScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        addrScroll.setAlignmentX(LEFT_ALIGNMENT);
        addrScroll.setBorder(fieldBorder());
        form.add(addrScroll);
        form.add(Box.createVerticalStrut(14));

        // -- Line item entry row --
        form.add(sectionLabel("Add Line Item"));
        JPanel itemRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        itemRow.setBackground(SNOW);
        itemRow.setAlignmentX(LEFT_ALIGNMENT);
        itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        productNameField = styledField(16);
        unitPriceField   = styledField(8);
        quantityField    = styledField(5);

        itemRow.add(fieldLabel("Product Name:"));  itemRow.add(productNameField);
        itemRow.add(fieldLabel("Unit Price ($):")); itemRow.add(unitPriceField);
        itemRow.add(fieldLabel("Qty:"));            itemRow.add(quantityField);

        JButton addBtn = colorButton("  + Add Item  ", TEAL);
        addBtn.addActionListener(e -> onAddItem());
        itemRow.add(addBtn);
        form.add(itemRow);
        form.add(Box.createVerticalStrut(6));

        // Item count feedback
        itemCountLabel = new JLabel("  Items in queue: 0");
        itemCountLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        itemCountLabel.setForeground(new Color(100, 120, 140));
        itemCountLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(itemCountLabel);

        // Output area
        outputArea = new JTextArea();
        outputArea.setFont(new Font("Courier New", Font.PLAIN, 13));
        outputArea.setEditable(false);
        outputArea.setBackground(Color.WHITE);
        outputArea.setMargin(new Insets(12, 16, 12, 16));
        outputArea.setText("(Add items then click  Generate Invoice)");
        JScrollPane outScroll = new JScrollPane(outputArea);
        outScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(4, 22, 4, 22),
                BorderFactory.createLineBorder(new Color(190, 210, 225), 1)));

        // Button bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        btnBar.setBackground(SNOW);

        JButton genBtn   = colorButton("  Generate Invoice  ", NAVY);
        genBtn.setFont(new Font("Arial", Font.BOLD, 14));
        genBtn.addActionListener(e -> onGenerate());

        JButton clearBtn = colorButton("  Clear All  ", RED_BTN);
        clearBtn.addActionListener(e -> onClear());

        btnBar.add(genBtn);
        btnBar.add(clearBtn);

        // Split pane
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, form, outScroll);
        split.setDividerSize(5);
        split.setResizeWeight(0.38);
        split.setBorder(null);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(SNOW);
        center.add(split,  BorderLayout.CENTER);
        center.add(btnBar, BorderLayout.SOUTH);

        root.add(titleBar, BorderLayout.NORTH);
        root.add(center,   BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────
    // Button handlers
    // ─────────────────────────────────────────────────────────────

    private void onAddItem() {
        String name  = productNameField.getText().trim();
        String price = unitPriceField.getText().trim();
        String qty   = quantityField.getText().trim();

        if (name.isEmpty() || price.isEmpty() || qty.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Product Name, Unit Price, and Quantity.",
                    "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double unitPrice = Double.parseDouble(price);
            int    quantity  = Integer.parseInt(qty);

            if (unitPrice < 0)  throw new NumberFormatException("Negative price");
            if (quantity  <= 0) throw new NumberFormatException("Non-positive qty");

            lineItems.add(new LineItem(new Product(name, unitPrice), quantity));
            itemCountLabel.setText("  Items in queue: " + lineItems.size());
            productNameField.setText("");
            unitPriceField.setText("");
            quantityField.setText("");
            productNameField.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unit Price must be a non-negative decimal and Quantity a positive integer.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onGenerate() {
        String address = addressArea.getText().trim();
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a customer address.", "Missing Address",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (lineItems.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No line items yet. Use \"+ Add Item\" first.", "No Items",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Invoice invoice = new Invoice(address);
        for (LineItem item : lineItems) {
            invoice.addItem(item);
        }
        outputArea.setText(invoice.toString());
    }

    private void onClear() {
        lineItems.clear();
        addressArea.setText("");
        productNameField.setText("");
        unitPriceField.setText("");
        quantityField.setText("");
        outputArea.setText("(Add items then click  Generate Invoice)");
        itemCountLabel.setText("  Items in queue: 0");
    }

    // ─────────────────────────────────────────────────────────────
    // UI helpers
    // ─────────────────────────────────────────────────────────────

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setForeground(TEAL);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        return l;
    }

    private JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(fieldBorder());
        return f;
    }

    private Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(175, 200, 218), 1),
                BorderFactory.createEmptyBorder(4, 7, 4, 7));
    }

    private JButton colorButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ─────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(InvoiceApp::new);
    }
}
