
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class InventoryDemandReorderManagement extends JFrame {

    private JTextField idField, nameField, supplierField;
    private JTextField stockField, demandField, minimumField, priceField;
    private JTextField searchField;

    private JTable table;
    private DefaultTableModel model;

    private JLabel totalLabel, lowStockLabel, valueLabel;
    private ArrayList<Product> products = new ArrayList<>();

    private final String FILE_NAME = "inventory_data.dat";

    // Product class
    static class Product implements Serializable {
        String id, name, supplier;
        int stock, demand, minimum;
        double price;

        Product(String id, String name, String supplier,
               int stock, int demand, int minimum, double price) {

            this.id = id;
            this.name = name;
            this.supplier = supplier;
            this.stock = stock;
            this.demand = demand;
            this.minimum = minimum;
            this.price = price;
        }

        int reorderQuantity() {
            return Math.max(0, demand + minimum - stock);
        }

        String status() {
            if (stock <= minimum)
                return "LOW STOCK";
            return "NORMAL";
        }
    }

    public InventoryDemandReorderManagement() {

        setTitle("Inventory Demand & Reorder Management");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadData();

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 244, 248));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(mainPanel);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 55, 90));
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("INVENTORY DEMAND & REORDER SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel subtitle = new JLabel("Stock tracking | Demand analysis | Reorder alerts");
        subtitle.setForeground(new Color(210, 225, 240));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        mainPanel.add(header, BorderLayout.NORTH);

        // Center area
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);

        // Dashboard
        JPanel dashboard = new JPanel(new GridLayout(1, 3, 10, 10));

        totalLabel = new JLabel("Total Products: 0");
        lowStockLabel = new JLabel("Low Stock: 0");
        valueLabel = new JLabel("Inventory Value: ₹0");

        dashboard.add(createCard(totalLabel, new Color(40, 100, 170)));
        dashboard.add(createCard(lowStockLabel, new Color(200, 80, 60)));
        dashboard.add(createCard(valueLabel, new Color(40, 140, 100)));

        centerPanel.add(dashboard, BorderLayout.NORTH);

        // Table
        String[] columns = {
            "ID", "Product Name", "Supplier", "Stock",
            "Demand", "Minimum Stock", "Price",
            "Reorder Qty", "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(27);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom section
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        // Input form
        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Product Details"));

        idField = new JTextField();
        nameField = new JTextField();
        supplierField = new JTextField();
        stockField = new JTextField();
        demandField = new JTextField();
        minimumField = new JTextField();
        priceField = new JTextField();

        form.add(new JLabel("Product ID:"));
        form.add(idField);
        form.add(new JLabel("Product Name:"));
        form.add(nameField);

        form.add(new JLabel("Supplier:"));
        form.add(supplierField);
        form.add(new JLabel("Current Stock:"));
        form.add(stockField);

        form.add(new JLabel("Expected Demand:"));
        form.add(demandField);
        form.add(new JLabel("Minimum Stock:"));
        form.add(minimumField);

        form.add(new JLabel("Unit Price (₹):"));
        form.add(priceField);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        bottomPanel.add(form, BorderLayout.NORTH);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 5));
        buttonPanel.setOpaque(false);

        JButton addButton = createButton("ADD", new Color(35, 145, 85));
        JButton updateButton = createButton("UPDATE", new Color(40, 110, 190));
        JButton deleteButton = createButton("DELETE", new Color(200, 65, 65));
        JButton clearButton = createButton("CLEAR", new Color(100, 100, 100));
        JButton reorderButton = createButton("REORDER REPORT", new Color(150, 90, 190));

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(reorderButton);

        // Search
        searchField = new JTextField(15);
        JButton searchButton = createButton("SEARCH", new Color(30, 130, 140));
        JButton showAllButton = createButton("SHOW ALL", new Color(80, 90, 110));

        buttonPanel.add(new JLabel("Search:"));
        buttonPanel.add(searchField);
        buttonPanel.add(searchButton);
        buttonPanel.add(showAllButton);

        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearFields());
        reorderButton.addActionListener(e -> showReorderReport());
        searchButton.addActionListener(e -> searchProducts());
        showAllButton.addActionListener(e -> refreshTable());

        // Table selection
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    idField.setText(model.getValueAt(row, 0).toString());
                    nameField.setText(model.getValueAt(row, 1).toString());
                    supplierField.setText(model.getValueAt(row, 2).toString());
                    stockField.setText(model.getValueAt(row, 3).toString());
                    demandField.setText(model.getValueAt(row, 4).toString());
                    minimumField.setText(model.getValueAt(row, 5).toString());
                    priceField.setText(model.getValueAt(row, 6).toString());
                }
            }
        });

        refreshTable();
        setVisible(true);
    }

    // Dashboard card
    private JPanel createCard(JLabel label, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    // Button design
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 11));
        return button;
    }

    // Read input
    private Product getInputProduct() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String supplier = supplierField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Product ID and Product Name are required!");
            return null;
        }

        try {
            int stock = Integer.parseInt(stockField.getText().trim());
            int demand = Integer.parseInt(demandField.getText().trim());
            int minimum = Integer.parseInt(minimumField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            if (stock < 0 || demand < 0 || minimum < 0 || price < 0) {
                JOptionPane.showMessageDialog(this,
                    "Values cannot be negative!");
                return null;
            }

            return new Product(id, name, supplier,
                stock, demand, minimum, price);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter valid numbers in Stock, Demand, Minimum Stock and Price!");
            return null;
        }
    }

    // ADD
    private void addProduct() {

        Product p = getInputProduct();
        if (p == null) return;

        for (Product existing : products) {
            if (existing.id.equalsIgnoreCase(p.id)) {
                JOptionPane.showMessageDialog(this,
                    "Product ID already exists!");
                return;
            }
        }

        products.add(p);
        saveData();
        refreshTable();
        clearFields();

        JOptionPane.showMessageDialog(this,
            "Product added successfully!");
    }

    // UPDATE
    private void updateProduct() {

        Product p = getInputProduct();
        if (p == null) return;

        for (int i = 0; i < products.size(); i++) {

            if (products.get(i).id.equalsIgnoreCase(p.id)) {

                products.set(i, p);
                saveData();
                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(this,
                    "Product updated successfully!");
                return;
            }
        }

        JOptionPane.showMessageDialog(this,
            "Product ID not found!");
    }

    // DELETE
    private void deleteProduct() {

        String id = idField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Select a product or enter its ID!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete product " + id + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean removed = products.removeIf(
            p -> p.id.equalsIgnoreCase(id));

        if (removed) {
            saveData();
            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(this,
                "Product deleted!");
        } else {
            JOptionPane.showMessageDialog(this,
                "Product not found!");
        }
    }

    // CLEAR
    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        supplierField.setText("");
        stockField.setText("");
        demandField.setText("");
        minimumField.setText("");
        priceField.setText("");
        table.clearSelection();
    }

    // REFRESH TABLE
    private void refreshTable() {

        model.setRowCount(0);

        for (Product p : products) {
            model.addRow(new Object[] {
                p.id,
                p.name,
                p.supplier,
                p.stock,
                p.demand,
                p.minimum,
                String.format("%.2f", p.price),
                p.reorderQuantity(),
                p.status()
            });
        }

        updateDashboard();
    }

    // DASHBOARD
    private void updateDashboard() {

        int low = 0;
        double totalValue = 0;

        for (Product p : products) {
            if (p.stock <= p.minimum)
                low++;

            totalValue += p.stock * p.price;
        }

        totalLabel.setText("Total Products: " + products.size());
        lowStockLabel.setText("Low Stock: " + low);
        valueLabel.setText(
            "Inventory Value: ₹" + String.format("%.2f", totalValue));
    }

    // SEARCH
    private void searchProducts() {

        String keyword = searchField.getText().trim().toLowerCase();

        if (keyword.isEmpty()) {
            refreshTable();
            return;
        }

        model.setRowCount(0);

        for (Product p : products) {

            if (p.id.toLowerCase().contains(keyword)
                || p.name.toLowerCase().contains(keyword)
                || p.supplier.toLowerCase().contains(keyword)) {

                model.addRow(new Object[] {
                    p.id, p.name, p.supplier, p.stock,
                    p.demand, p.minimum,
                    String.format("%.2f", p.price),
                    p.reorderQuantity(), p.status()
                });
            }
        }
    }

    // REORDER REPORT
    private void showReorderReport() {

        StringBuilder report = new StringBuilder();

        report.append("===== REORDER REPORT =====\n\n");

        boolean found = false;

        for (Product p : products) {

            if (p.stock <= p.minimum || p.reorderQuantity() > 0) {

                found = true;

                report.append("Product: ")
                      .append(p.name)
                      .append("\nID: ")
                      .append(p.id)
                      .append("\nCurrent Stock: ")
                      .append(p.stock)
                      .append("\nExpected Demand: ")
                      .append(p.demand)
                      .append("\nMinimum Stock: ")
                      .append(p.minimum)
                      .append("\nSuggested Reorder: ")
                      .append(p.reorderQuantity())
                      .append("\nSupplier: ")
                      .append(p.supplier)
                      .append("\n--------------------------\n");
            }
        }

        if (!found)
            report.append("No products need reordering.");

        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this,
            scroll, "Reorder Report",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // SAVE DATA
    private void saveData() {

        try (ObjectOutputStream out =
             new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            out.writeObject(products);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving data!");
        }
    }

    // LOAD DATA
    @SuppressWarnings("unchecked")
    private void loadData() {

        File file = new File(FILE_NAME);

        if (!file.exists()) return;

        try (ObjectInputStream in =
             new ObjectInputStream(new FileInputStream(file))) {

            products = (ArrayList<Product>) in.readObject();

        } catch (Exception ex) {
            products = new ArrayList<>();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new InventoryDemandReorderManagement());
    }
}
