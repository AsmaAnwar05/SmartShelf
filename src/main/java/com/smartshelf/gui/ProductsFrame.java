
package com.smartshelf.gui;

import com.smartshelf.model.Product;
import com.smartshelf.service.ProductService;
import com.smartshelf.service.InventoryPrintService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductsFrame extends JFrame {

    private final ProductService productService = new ProductService();
    private final InventoryPrintService printService =
            new InventoryPrintService();

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JComboBox<String> filterCombo;

    private String loggedInUserName = "Unknown User";

    public ProductsFrame() {
        this("Unknown User");
    }

    public ProductsFrame(String userName) {
        this.loggedInUserName =
                (userName == null || userName.isBlank())
                        ? "Unknown User" : userName;

        buildUI();
        loadProducts();
    }

    private void buildUI() {
        setTitle("SmartShelf - Products");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        main.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("Products Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        filterCombo = new JComboBox<>(new String[]{
                "All Products",
                "Expiring Soon",
                "Low Stock"
        });

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tools.setOpaque(false);
        tools.add(new JLabel("Filter:"));
        tools.add(filterCombo);
        tools.add(searchField);
        tools.add(searchButton);
        tools.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(tools, BorderLayout.EAST);

        model = new DefaultTableModel(
                new String[]{
                        "Product ID",
                        "Product Name",
                        "Purchase Price",
                        "Selling Price",
                        "Available Stock",
                        "Low Stock Threshold"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(27);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton addButton = new JButton("Add Product");
        JButton editButton = new JButton("Edit Product");
        JButton deleteButton = new JButton("Delete Product");
        JButton printButton = new JButton("Print Inventory");

        JPanel actions = new JPanel(new FlowLayout());
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(printButton);

        main.add(top, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(actions, BorderLayout.SOUTH);

        setContentPane(main);

        searchButton.addActionListener(e -> loadProducts());
        searchField.addActionListener(e -> loadProducts());
        filterCombo.addActionListener(e -> loadProducts());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            filterCombo.setSelectedIndex(0);
            loadProducts();
        });

        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        printButton.addActionListener(
                e -> printService.printInventory(loggedInUserName)
        );
    }

    private void loadProducts() {
        try {
            String keyword = searchField.getText().trim();
            String filter = (String) filterCombo.getSelectedItem();

            List<Product> products;

            if ("Expiring Soon".equals(filter)) {
                products = productService.getExpiringSoonProducts();
            } else if ("Low Stock".equals(filter)) {
                products = productService.getLowStockProducts();
            } else {
                products = productService.getAllProducts();
            }

            model.setRowCount(0);

            for (Product product : products) {
                if (!keyword.isEmpty()
                        && !product.getProductName()
                        .toLowerCase()
                        .contains(keyword.toLowerCase())) {
                    continue;
                }

                model.addRow(new Object[]{
                        product.getProductId(),
                        product.getProductName(),
                        product.getPurchasePrice(),
                        product.getOriginalSellingPrice(),
                        productService.getAvailableStock(
                                product.getProductId()
                        ),
                        product.getLowStockThreshold()
                });
            }

        } catch (RuntimeException ex) {
            showError("Could not load products: " + ex.getMessage());
        }
    }

    private void addProduct() {
        JTextField name = new JTextField();
        JTextField purchase = new JTextField();
        JTextField selling = new JTextField();
        JTextField threshold = new JTextField();

        Object[] fields = {
                "Product Name:", name,
                "Purchase Price:", purchase,
                "Selling Price:", selling,
                "Low Stock Threshold:", threshold
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Product",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            boolean saved = productService.addProduct(
                    name.getText(),
                    new BigDecimal(purchase.getText().trim()),
                    new BigDecimal(selling.getText().trim()),
                    Integer.parseInt(threshold.getText().trim())
            );

            if (saved) {
                JOptionPane.showMessageDialog(
                        this,
                        "Product added successfully."
                );
                loadProducts();
            } else {
                showError("Could not add product.");
            }

        } catch (NumberFormatException ex) {
            showError("Enter valid numbers for prices and threshold.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void editProduct() {
        Product old = getSelectedProduct();

        if (old == null) {
            return;
        }

        JTextField name = new JTextField(old.getProductName());
        JTextField purchase = new JTextField(
                old.getPurchasePrice().toString()
        );
        JTextField selling = new JTextField(
                old.getOriginalSellingPrice().toString()
        );
        JTextField threshold = new JTextField(
                String.valueOf(old.getLowStockThreshold())
        );

        Object[] fields = {
                "Product Name:", name,
                "Purchase Price:", purchase,
                "Selling Price:", selling,
                "Low Stock Threshold:", threshold
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Edit Product",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            old.setProductName(name.getText().trim());
            old.setPurchasePrice(
                    new BigDecimal(purchase.getText().trim())
            );
            old.setOriginalSellingPrice(
                    new BigDecimal(selling.getText().trim())
            );
            old.setLowStockThreshold(
                    Integer.parseInt(threshold.getText().trim())
            );

            if (productService.updateProduct(old)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Product updated successfully."
                );
                loadProducts();
            } else {
                showError("Product update failed.");
            }

        } catch (NumberFormatException ex) {
            showError("Enter valid numbers for prices and threshold.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteProduct() {
        Product product = getSelectedProduct();

        if (product == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete product " + product.getProductName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (productService.deleteProduct(product.getProductId())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Product deleted successfully."
                );
                loadProducts();
            } else {
                showError("Product could not be deleted.");
            }

        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private Product getSelectedProduct() {
        int row = table.getSelectedRow();

        if (row < 0) {
            showError("Please select a product first.");
            return null;
        }

        int productId = (int) model.getValueAt(row, 0);
        Product product = productService.getProductById(productId);

        if (product == null) {
            showError("Selected product was not found.");
        }

        return product;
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
