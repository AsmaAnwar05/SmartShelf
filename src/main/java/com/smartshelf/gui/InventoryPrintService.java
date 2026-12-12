
package com.smartshelf.service;

import com.smartshelf.model.Product;

import java.awt.*;
import java.awt.print.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;

public class InventoryPrintService {

    private final ProductService productService = new ProductService();

    public void printInventory(String userName) {

        try {
            List<Product> products = productService.getAllProducts();

            if (products == null || products.isEmpty()) {
                JOptionPane.showMessageDialog(
                        null, "No products available to print."
                );
                return;
            }

            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("SmartShelf Inventory Report");

            job.setPrintable((graphics, pageFormat, pageIndex) -> {

                int rowsPerPage = Math.max(
                        1,
                        (int) ((pageFormat.getImageableHeight() - 150) / 25)
                );

                int totalPages = (int) Math.ceil(
                        (double) products.size() / rowsPerPage
                );

                if (pageIndex >= totalPages) {
                    return Printable.NO_SUCH_PAGE;
                }

                Graphics2D g = (Graphics2D) graphics.create();

                try {
                    g.translate(
                            pageFormat.getImageableX(),
                            pageFormat.getImageableY()
                    );

                    double width = pageFormat.getImageableWidth();

                    g.setColor(Color.BLACK);
                    g.setFont(new Font("Arial", Font.BOLD, 20));
                    drawCentered(g, "SMARTSHELF", width, 25);

                    g.setFont(new Font("Arial", Font.BOLD, 14));
                    drawCentered(g, "PRODUCT INVENTORY REPORT", width, 48);

                    g.setFont(new Font("Arial", Font.PLAIN, 11));
                    g.drawString("User: " + userName, 5, 75);
                    g.drawString(
                            "Print Date: " + LocalDate.now().format(
                                    DateTimeFormatter.ofPattern("dd-MM-yyyy")
                            ), 5, 95
                    );

                    String[] headers = {
                            "ID", "Product Name", "Purchase Price",
                            "Selling Price", "Stock", "Low Stock Limit"
                    };

                    int[] columnWidths = {35, 130, 95, 95, 85, 105};

                    int y = 115;
                    int rowHeight = 25;

                    g.setFont(new Font("Arial", Font.BOLD, 9));

                    int x = 0;

                    for (int i = 0; i < headers.length; i++) {
                        g.drawRect(x, y, columnWidths[i], rowHeight);
                        g.drawString(headers[i], x + 3, y + 16);
                        x += columnWidths[i];
                    }

                    g.setFont(new Font("Arial", Font.PLAIN, 9));

                    int start = pageIndex * rowsPerPage;
                    int end = Math.min(
                            start + rowsPerPage, products.size()
                    );

                    for (int i = start; i < end; i++) {

                        Product p = products.get(i);

                        Object[] values = {
                                p.getProductId(),
                                p.getProductName(),
                                p.getPurchasePrice(),
                                p.getOriginalSellingPrice(),
                                productService.getAvailableStock(p.getProductId()),
                                p.getLowStockThreshold()
                        };

                        y += rowHeight;
                        x = 0;

                        for (int j = 0; j < values.length; j++) {

                            g.drawRect(x, y, columnWidths[j], rowHeight);

                            String value = String.valueOf(values[j]);

                            FontMetrics fm = g.getFontMetrics();

                            while (!value.isEmpty()
                                    && fm.stringWidth(value) > columnWidths[j] - 6) {
                                value = value.substring(0, value.length() - 1);
                            }

                            g.drawString(value, x + 3, y + 16);
                            x += columnWidths[j];
                        }
                    }

                    if (pageIndex == totalPages - 1) {

                        y += 40;

                        int totalStock = 0;

                        for (Product p : products) {
                            totalStock += productService.getAvailableStock(
                                    p.getProductId()
                            );
                        }

                        g.setFont(new Font("Arial", Font.BOLD, 11));

                        g.drawString(
                                "Total Products: " + products.size(), 5, y
                        );

                        g.drawString(
                                "Total Available Stock: " + totalStock,
                                5, y + 20
                        );
                    }

                    g.setFont(new Font("Arial", Font.PLAIN, 9));
                    g.drawString(
                            "Page " + (pageIndex + 1) + " of " + totalPages,
                            5,
                            (int) pageFormat.getImageableHeight() - 10
                    );

                    return Printable.PAGE_EXISTS;

                } finally {
                    g.dispose();
                }
            });

            if (job.printDialog()) {
                job.print();
            }

        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Printing failed: " + ex.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void drawCentered(
            Graphics2D g,
            String text,
            double width,
            int y
    ) {
        int x = (int) (
                (width - g.getFontMetrics().stringWidth(text)) / 2
        );

        g.drawString(text, Math.max(0, x), y);
    }
}
