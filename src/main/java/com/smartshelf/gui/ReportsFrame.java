package com.smartshelf.gui;

import com.smartshelf.dao.ProductDAO;
import com.smartshelf.dao.BatchDAO;
import com.smartshelf.model.Product;
import com.smartshelf.model.Batch;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ReportsFrame extends JFrame {

    private final ProductDAO productDAO = new ProductDAO();
    private final BatchDAO batchDAO = new BatchDAO();

    private JTable stockTable;
    private JTable lowStockTable;
    private JTable expiryTable;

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
                "Current Stock", "Low Stock Threshold", "Status"
        );

        lowStockModel = createModel(
                "Product ID", "Product Name",
                "Current Stock", "Threshold"
        );

        expiryModel = createModel(
                "Batch ID", "Product Name",
                "Batch Number", "Quantity",
                "Expiry Date", "Status"
        );

        stockTable = new JTable(stockModel);
        lowStockTable = new JTable(lowStockModel);
        expiryTable = new JTable(expiryModel);

        tabs.addTab("Stock Report", createPanel(stockTable));
        tabs.addTab("Low Stock Report", createPanel(lowStockTable));
        tabs.addTab("Expiry Report", createPanel(expiryTable));

        JButton refreshButton = new JButton("Refresh Reports");

        refreshButton.addActionListener(e -> loadReports());

        JPanel bottom = new JPanel();
        bottom.add(refreshButton);

        add(new JLabel("Reports Management",
                SwingConstants.CENTER), BorderLayout.NORTH);

        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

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

        List<Product> products = productDAO.findAll();

        LocalDate today = LocalDate.now();
        LocalDate expiryLimit = today.plusDays(30);

        for (Product product : products) {

            List<Batch> batches =
                    batchDAO.findAvailableByProduct(product.getProductId());

            int totalStock = 0;

            for (Batch batch : batches) {
                totalStock += batch.getQuantity();
            }

            int threshold = product.getLowStockThreshold();

            String status = totalStock <= threshold
                    ? "Low Stock" : "Available";

            stockModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    totalStock,
                    threshold,
                    status
            });

            if (totalStock <= threshold) {

                lowStockModel.addRow(new Object[]{
                        product.getProductId(),
                        product.getProductName(),
                        totalStock,
                        threshold
                });
            }

            List<Batch> allBatches =
                    batchDAO.findByProduct(product.getProductId());

            for (Batch batch : allBatches) {

                LocalDate expiry = batch.getExpiryDate();

                if (expiry == null ||
                        expiry.isAfter(expiryLimit)) {
                    continue;
                }

                String expiryStatus;

                if (expiry.isBefore(today)) {
                    expiryStatus = "Expired";
                } else if (!expiry.isAfter(today.plusDays(7))) {
                    expiryStatus = "Expiring Soon";
                } else {
                    expiryStatus = "Upcoming";
                }

                expiryModel.addRow(new Object[]{
                        batch.getBatchId(),
                        product.getProductName(),
                        batch.getBatchNumber(),
                        batch.getQuantity(),
                        expiry,
                        expiryStatus
                });
            }
        }
    }
}
