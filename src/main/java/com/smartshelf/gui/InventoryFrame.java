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
        setTitle("SmartShelf - Batch Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(240, 245, 250));
        main.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("Batch Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        model = new DefaultTableModel(
                new String[]{
                        "Batch ID",
                        "Product ID",
                        "Product Name",
                        "Batch Number",
                        "Quantity",
                        "Expiry Date"
                },
                0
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

        JButton addButton = new JButton("Add Batch");
        JButton editButton = new JButton("Edit Batch");
        JButton deleteButton = new JButton("Delete Batch");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        main.add(title, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        setContentPane(main);

        addButton.addActionListener(e -> addBatch());
        editButton.addActionListener(e -> editBatch());
        deleteButton.addActionListener(e -> deleteBatch());
        refreshButton.addActionListener(e -> loadInventory());
    }

    // BatchService returns only batches whose expiry date is today or later.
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

        for (Product product : productService.getAllProducts()) {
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
                    Product product = (Product) value;
                    setText(
                            product.getProductId()
                                    + " - "
                                    + product.getProductName()
                    );
                }

                return this;
            }
        });

        return combo;
    }

    private void addBatch() {
        JComboBox<Product> productCombo = createProductCombo();

        if (productCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please add a product first."
            );
            return;
        }

        JTextField batchNumber = new JTextField();
        JTextField quantity = new JTextField();
        JTextField expiryDate = new JTextField();

        Object[] fields = {
                "Select Product:", productCombo,
                "Batch Number:", batchNumber,
                "Initial Quantity:", quantity,
                "Expiry Date (YYYY-MM-DD):", expiryDate
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Batch",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Product product =
                    (Product) productCombo.getSelectedItem();

            if (product == null) {
                return;
            }

            String number = batchNumber.getText().trim();
            int qty = Integer.parseInt(quantity.getText().trim());
            LocalDate expiry = LocalDate.parse(
                    expiryDate.getText().trim()
            );

            if (number.isEmpty() || qty < 0) {
                throw new IllegalArgumentException(
                        "Enter valid batch information."
                );
            }

            if (batchService.addBatch(
                    product.getProductId(),
                    number,
                    qty,
                    expiry
            )) {
                JOptionPane.showMessageDialog(
                        this,
                        "Batch added successfully."
                );
                loadInventory();
            } else {
                showError("Could not add batch.");
            }

        } catch (NumberFormatException ex) {
            showError("Enter a valid quantity.");
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private Batch getSelectedBatch() {
        int row = table.getSelectedRow();

        if (row < 0) {
            showError("Please select a batch first.");
            return null;
        }

        int batchId = (int) model.getValueAt(row, 0);
        return batchService.getBatchById(batchId);
    }

    // Batch editing does not change quantity.
    // Quantity is changed only through Stock In / Stock Out.
    private void editBatch() {
        Batch old = getSelectedBatch();

        if (old == null) {
            showError("Selected batch is not available.");
            return;
        }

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

        JTextField expiryDate =
                new JTextField(old.getExpiryDate().toString());

        Object[] fields = {
                "Select Product:", productCombo,
                "Batch Number:", batchNumber,
                "Expiry Date (YYYY-MM-DD):", expiryDate
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Edit Batch",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Product product =
                    (Product) productCombo.getSelectedItem();

            if (product == null) {
                return;
            }

            String number = batchNumber.getText().trim();

            if (number.isEmpty()) {
                throw new IllegalArgumentException(
                        "Batch number is required."
                );
            }

            Batch updated = new Batch(
                    old.getBatchId(),
                    product.getProductId(),
                    old.getQuantity(),
                    number,
                    LocalDate.parse(expiryDate.getText().trim())
            );

            if (batchService.updateBatch(updated)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Batch updated successfully."
                );
                loadInventory();
            } else {
                showError("Batch update failed.");
            }

        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        }
    }

    private void deleteBatch() {
        Batch batch = getSelectedBatch();

        if (batch == null) {
            showError("Selected batch is not available.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete batch " + batch.getBatchNumber() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (batchService.deleteBatch(batch.getBatchId())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Batch deleted successfully."
                );
                loadInventory();
            } else {
                showError(
                        "Batch could not be deleted. "
                                + "Only zero-quantity batches can be deleted."
                );
            }

        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "SmartShelf",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
