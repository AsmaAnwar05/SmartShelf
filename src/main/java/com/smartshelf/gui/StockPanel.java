package com.smartshelf.gui;

import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Product;
import com.smartshelf.model.Batch;
import com.smartshelf.service.BatchService;
import com.smartshelf.service.StockService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StockPanel extends JFrame {

    private final ProductDAO productDAO = new ProductDAO();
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
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridLayout(6, 2, 12, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JLabel heading = new JLabel("Stock Management");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        productCombo = new JComboBox<>();
        batchCombo = new JComboBox<>();

        quantityLabel = new JLabel("Current Quantity: 0");
        quantityField = new JTextField();

        JButton stockInButton = new JButton("Stock In");
        JButton stockOutButton = new JButton("Stock Out");
        JButton refreshButton = new JButton("Refresh");

        mainPanel.add(heading);
        mainPanel.add(new JLabel(""));

        mainPanel.add(new JLabel("Select Product:"));
        mainPanel.add(productCombo);

        mainPanel.add(new JLabel("Select Batch:"));
        mainPanel.add(batchCombo);

        mainPanel.add(new JLabel("Current Quantity:"));
        mainPanel.add(quantityLabel);

        mainPanel.add(new JLabel("Enter Quantity:"));
        mainPanel.add(quantityField);

        mainPanel.add(stockInButton);
        mainPanel.add(stockOutButton);

        add(mainPanel, BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        // Product selection
        productCombo.addActionListener(e -> loadBatches(-1));

        // Batch selection
        batchCombo.addActionListener(e -> updateQuantityLabel());

        // Stock In
        stockInButton.addActionListener(e -> updateStock(true));

        // Stock Out
        stockOutButton.addActionListener(e -> updateStock(false));

        // Refresh
        refreshButton.addActionListener(e -> {
            loadProducts();
            loadBatches(-1);
        });
    }

    private void loadProducts() {

        productCombo.removeAllItems();

        List<Product> products = productDAO.findAll();

        for (Product product : products) {
            productCombo.addItem(product);
        }

        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus
                );

                if (value instanceof Product) {
                    setText(((Product) value).getProductName());
                }

                return this;
            }
        });

        if (productCombo.getItemCount() == 0) {
            quantityLabel.setText("Current Quantity: 0");
            batchCombo.removeAllItems();
        }
    }

    private void loadBatches(int preferredBatchId) {

        batchCombo.removeAllItems();

        Product product = (Product) productCombo.getSelectedItem();

        if (product == null) {
            updateQuantityLabel();
            return;
        }

        List<Batch> batches =
                batchService.getAvailableBatches(product.getProductId());

        for (Batch batch : batches) {
            batchCombo.addItem(batch);
        }

        batchCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus
                );

                if (value instanceof Batch) {
                    Batch batch = (Batch) value;
                    setText(batch.getBatchNumber()
                            + " | Expiry: " + batch.getExpiryDate());
                }

                return this;
            }
        });

        if (preferredBatchId > 0) {
            for (int i = 0; i < batchCombo.getItemCount(); i++) {
                if (batchCombo.getItemAt(i).getBatchId()
                        == preferredBatchId) {
                    batchCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        updateQuantityLabel();
    }

    private void updateQuantityLabel() {

        Batch batch = (Batch) batchCombo.getSelectedItem();

        if (batch == null) {
            quantityLabel.setText("Current Quantity: 0");
        } else {
            quantityLabel.setText(
                    "Current Quantity: " + batch.getQuantity()
            );
        }
    }

    private void updateStock(boolean stockIn) {

        Batch batch = (Batch) batchCombo.getSelectedItem();

        if (batch == null) {
            JOptionPane.showMessageDialog(
                    this, "Please select a batch."
            );
            return;
        }

        try {
            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            boolean success;

            if (stockIn) {
                success = stockService.stockIn(
                        batch.getBatchId(), quantity
                );
            } else {
                success = stockService.stockOut(
                        batch.getBatchId(), quantity
                );
            }

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        stockIn
                                ? "Stock added successfully!"
                                : "Stock removed successfully!"
                );

                quantityField.setText("");

                loadBatches(batch.getBatchId());

            } else {
                JOptionPane.showMessageDialog(
                        this, "Stock operation failed."
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this, "Enter a valid quantity."
            );

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage()
            );
        }
    }
}