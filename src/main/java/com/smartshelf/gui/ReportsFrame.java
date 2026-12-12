
package com.smartshelf.gui;

import com.smartshelf.model.Product;
import com.smartshelf.model.Batch;
import com.smartshelf.service.ProductService;
import com.smartshelf.service.BatchService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ReportsFrame extends JFrame {

    private final ProductService productService = new ProductService();
    private final BatchService batchService = new BatchService();

    private DefaultTableModel stockModel;
    private DefaultTableModel lowStockModel;
    private DefaultTableModel expiryModel;

    public ReportsFrame() {

        setTitle("SmartShelf - Reports");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        stockModel = createModel(
                "Product ID", "Product Name",
                "Current Stock", "Low Stock Threshold", "Status");

        lowStockModel = createModel(
                "Product ID", "Product Name",
                "Current Stock", "Threshold");

        expiryModel = createModel(
                "Batch ID", "Product Name", "Batch Number",
                "Quantity", "Expiry Date", "Status");

        tabs.addTab("Stock Report",
                createPanel(new JTable(stockModel)));

        tabs.addTab("Low Stock Report",
                createPanel(new JTable(lowStockModel)));

        tabs.addTab("Expiry Report",
                createPanel(new JTable(expiryModel)));

        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(e -> loadReports());

        add(new JLabel("Reports Management",
                SwingConstants.CENTER), BorderLayout.NORTH);

        add(tabs, BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        loadReports();
    }

    private DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createPanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadReports() {

        stockModel.setRowCount(0);
        lowStockModel.setRowCount(0);
        expiryModel.setRowCount(0);

        LocalDate today = LocalDate.now();
        LocalDate expiryLimit = today.plusDays(30);

        List<Product> products = productService.getAllProducts();

        for (Product product : products) {

            int totalStock =
                    productService.getAvailableStock(product.getProductId());

            int threshold = product.getLowStockThreshold();

            stockModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    totalStock,
                    threshold,
                    totalStock <= threshold ? "Low Stock" : "Available"
            });

            if (totalStock <= threshold) {
                lowStockModel.addRow(new Object[]{
                        product.getProductId(),
                        product.getProductName(),
                        totalStock,
                        threshold
                });
            }

            List<Batch> batches =
                    batchService.getBatchesByProduct(product.getProductId());

            for (Batch batch : batches) {

                LocalDate expiry = batch.getExpiryDate();

                if (expiry == null || expiry.isAfter(expiryLimit)) {
                    continue;
                }

                String status;

                if (expiry.isBefore(today)) {
                    status = "Expired";
                } else if (!expiry.isAfter(today.plusDays(7))) {
                    status = "Expiring Soon";
                } else {
                    status = "Upcoming";
                }

                expiryModel.addRow(new Object[]{
                        batch.getBatchId(),
                        product.getProductName(),
                        batch.getBatchNumber(),
                        batch.getQuantity(),
                        expiry,
                        status
                });
            }
        }
    }
}
