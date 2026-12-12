
package com.smartshelf.gui;

import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.service.BatchService;
import com.smartshelf.service.ProductService;
import com.smartshelf.service.StockService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StockPanel extends JFrame {

    private final ProductService productService = new ProductService();
    private final BatchService batchService = new BatchService();
    private final StockService stockService = new StockService();

    private JComboBox<Product> productCombo;
    private JComboBox<Batch> batchCombo;
    private JLabel quantityLabel;
    private JTextField quantityField;

    public StockPanel() {
        buildUI();
        loadProducts();
    }

    private void buildUI() {

        setTitle("SmartShelf - Stock Management");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        productCombo = new JComboBox<>();
        batchCombo = new JComboBox<>();
        quantityLabel = new JLabel("Current Quantity: 0");
        quantityField = new JTextField();

        JButton inButton = new JButton("Stock In");
        JButton outButton = new JButton("Stock Out");
        JButton refreshButton = new JButton("Refresh");

        panel.add(new JLabel("Select Product:"));
        panel.add(productCombo);

        panel.add(new JLabel("Select Batch:"));
        panel.add(batchCombo);

        panel.add(new JLabel("Current Quantity:"));
        panel.add(quantityLabel);

        panel.add(new JLabel("Enter Quantity:"));
        panel.add(quantityField);

        panel.add(inButton);
        panel.add(outButton);

        add(panel, BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        productCombo.addActionListener(e -> loadBatches());
        batchCombo.addActionListener(e -> updateQuantityLabel());

        inButton.addActionListener(e -> updateStock(true));
        outButton.addActionListener(e -> updateStock(false));

        refreshButton.addActionListener(e -> {
            loadProducts();
            loadBatches();
        });
    }

    private void loadProducts() {

        productCombo.removeAllItems();

        List<Product> products = productService.getAllProducts();

        for (Product product : products) {
            productCombo.addItem(product);
        }

        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                if (value instanceof Product) {
                    setText(((Product) value).getProductName());
                }

                return this;
            }
        });

        loadBatches();
    }

    private void loadBatches() {

        batchCombo.removeAllItems();

        Product product = (Product) productCombo.getSelectedItem();

        if (product == null) {
            updateQuantityLabel();
            return;
        }

        for (Batch batch : batchService.getAvailableBatches(
                product.getProductId())) {
            batchCombo.addItem(batch);
        }

        batchCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                if (value instanceof Batch) {
                    Batch batch = (Batch) value;
                    setText(batch.getBatchNumber()
                            + " | Expiry: " + batch.getExpiryDate());
                }

                return this;
            }
        });

        updateQuantityLabel();
    }

    private void updateQuantityLabel() {

        Batch batch = (Batch) batchCombo.getSelectedItem();

        quantityLabel.setText(batch == null
                ? "Current Quantity: 0"
                : "Current Quantity: " + batch.getQuantity());
    }

    private void updateStock(boolean stockIn) {

        Batch batch = (Batch) batchCombo.getSelectedItem();

        if (batch == null) {
            showError("Please select a batch.");
            return;
        }

        try {
            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            boolean success = stockIn
                    ? stockService.stockIn(batch.getBatchId(), quantity)
                    : stockService.stockOut(batch.getBatchId(), quantity);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        stockIn ? "Stock added successfully!"
                                : "Stock removed successfully!");

                quantityField.setText("");
                loadBatches();

            } else {
                showError("Stock operation failed.");
            }

        } catch (NumberFormatException ex) {
            showError("Enter a valid quantity.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "SmartShelf",
                JOptionPane.ERROR_MESSAGE);
    }
}
