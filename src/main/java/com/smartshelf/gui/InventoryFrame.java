
package com.smartshelf.gui;

import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.service.BatchService;
import com.smartshelf.service.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class InventoryFrame extends JFrame {

    private final BatchService batchService = new BatchService();
    private final ProductService productService = new ProductService();

    private JTable table;
    private DefaultTableModel model;

    public InventoryFrame() {
        buildUI();
        loadInventory();
    }

    private void buildUI() {

        setTitle("SmartShelf - Inventory Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(240, 245, 250));
        main.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("Inventory Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        model = new DefaultTableModel(
                new String[]{
                        "Batch ID",
                        "Product ID",
                        "Product Name",
                        "Batch Number",
                        "Quantity",
                        "Expiry Date"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(table);

        JButton addButton = new JButton("Add Batch");
        JButton updateButton = new JButton("Update Batch");
        JButton quantityButton = new JButton("Update Quantity");
        JButton deleteButton = new JButton("Delete Batch");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setOpaque(false);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(quantityButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        main.add(title, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        addButton.addActionListener(e -> addBatch());
        updateButton.addActionListener(e -> updateBatch());
        quantityButton.addActionListener(e -> updateQuantity());
        deleteButton.addActionListener(e -> deleteBatch());
        refreshButton.addActionListener(e -> loadInventory());
    }

    private void loadInventory() {

        model.setRowCount(0);

        List<Product> products = productService.getAllProducts();

        for (Product product : products) {

            List<Batch> batches =
                    batchService.getBatchesByProduct(
                            product.getProductId()
                    );

            for (Batch batch : batches) {

                model.addRow(new Object[]{
                        batch.getBatchId(),
                        batch.getProductId(),
                        product.getProductName(),
                        batch.getBatchNumber(),
                        batch.getQuantity(),
                        batch.getExpiryDate()
                });
            }
        }
    }

    private JComboBox<Product> createProductCombo() {

        JComboBox<Product> combo = new JComboBox<>();

        List<Product> products = productService.getAllProducts();

        for (Product product : products) {
            combo.addItem(product);
        }

        combo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focus
            ) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus
                );

                if (value instanceof Product) {
                    Product p = (Product) value;

                    setText(
                            p.getProductId() + " - " + p.getProductName()
                    );
                }

                return this;
            }
        });

        return combo;
    }

    private void addBatch() {

        JComboBox<Product> productCombo = createProductCombo();

        JTextField batchNumber = new JTextField();
        JTextField quantity = new JTextField();
        JTextField expiryDate = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Select Product"));
        panel.add(productCombo);

        panel.add(new JLabel("Batch Number"));
        panel.add(batchNumber);

        panel.add(new JLabel("Quantity"));
        panel.add(quantity);

        panel.add(new JLabel("Expiry Date (YYYY-MM-DD)"));
        panel.add(expiryDate);

        if (productCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please add a product first.");
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add New Batch",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            Product product =
                    (Product) productCombo.getSelectedItem();

            if (product == null) return;

            String number = batchNumber.getText().trim();

            if (number.isEmpty()) {
                throw new IllegalArgumentException(
                        "Batch number is required."
                );
            }

            int qty = Integer.parseInt(
                    quantity.getText().trim()
            );

            LocalDate expiry = LocalDate.parse(
                    expiryDate.getText().trim()
            );

            if (qty < 0) {
                throw new IllegalArgumentException(
                        "Quantity cannot be negative."
                );
            }

            boolean success = batchService.addBatch(
                    product.getProductId(),
                    number,
                    qty,
                    expiry
            );

            if (success) {

                JOptionPane.showMessageDialog(this,
                        "Batch added successfully!");

                loadInventory();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to add batch.");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity.");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private Batch getSelectedBatch() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a batch first.");
            return null;
        }

        try {

            int batchId = (int) model.getValueAt(row, 0);
            int productId = (int) model.getValueAt(row, 1);
            String batchNumber = (String) model.getValueAt(row, 3);
            int quantity = (int) model.getValueAt(row, 4);

            LocalDate expiryDate = LocalDate.parse(
                    model.getValueAt(row, 5).toString()
            );

            return new Batch(
                    batchId,
                    productId,
                    quantity,
                    batchNumber,
                    expiryDate
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Could not read selected batch.");

            return null;
        }
    }

    private void updateBatch() {

        Batch old = getSelectedBatch();

        if (old == null) return;

        JComboBox<Product> productCombo = createProductCombo();

        for (int i = 0; i < productCombo.getItemCount(); i++) {

            if (productCombo.getItemAt(i).getProductId()
                    == old.getProductId()) {

                productCombo.setSelectedIndex(i);
                break;
            }
        }

        JTextField batchNumber =
                new JTextField(old.getBatchNumber());

        JTextField quantity =
                new JTextField(String.valueOf(old.getQuantity()));

        JTextField expiryDate =
                new JTextField(old.getExpiryDate().toString());

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Select Product"));
        panel.add(productCombo);

        panel.add(new JLabel("Batch Number"));
        panel.add(batchNumber);

        panel.add(new JLabel("Quantity"));
        panel.add(quantity);

        panel.add(new JLabel("Expiry Date (YYYY-MM-DD)"));
        panel.add(expiryDate);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Batch",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            Product product =
                    (Product) productCombo.getSelectedItem();

            if (product == null) return;

            String number = batchNumber.getText().trim();

            if (number.isEmpty()) {
                throw new IllegalArgumentException(
                        "Batch number is required."
                );
            }

            int qty = Integer.parseInt(
                    quantity.getText().trim()
            );

            if (qty < 0) {
                throw new IllegalArgumentException(
                        "Quantity cannot be negative."
                );
            }

            Batch updated = new Batch(
                    old.getBatchId(),
                    product.getProductId(),
                    qty,
                    number,
                    LocalDate.parse(expiryDate.getText().trim())
            );

            if (batchService.updateBatch(updated)) {

                JOptionPane.showMessageDialog(this,
                        "Batch updated successfully!");

                loadInventory();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Update failed.");
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void updateQuantity() {

        Batch batch = getSelectedBatch();

        if (batch == null) return;

        String input = JOptionPane.showInputDialog(
                this,
                "Enter new quantity:",
                batch.getQuantity()
        );

        if (input == null) return;

        try {

            int quantity = Integer.parseInt(input.trim());

            if (quantity < 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity cannot be negative.");
                return;
            }

            Batch updated = new Batch(
                    batch.getBatchId(),
                    batch.getProductId(),
                    quantity,
                    batch.getBatchNumber(),
                    batch.getExpiryDate()
            );

            if (batchService.updateBatch(updated)) {

                JOptionPane.showMessageDialog(this,
                        "Quantity updated successfully!");

                loadInventory();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Quantity update failed.");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity.");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void deleteBatch() {

        Batch batch = getSelectedBatch();

        if (batch == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete batch " + batch.getBatchNumber() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            try {

                if (batchService.deleteBatch(batch.getBatchId())) {

                    JOptionPane.showMessageDialog(this,
                            "Batch deleted successfully!");

                    loadInventory();

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Batch deletion failed.");
                }

            } catch (IllegalStateException ex) {

                JOptionPane.showMessageDialog(this,
                        ex.getMessage());

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage());
            }
        }
    }
}
