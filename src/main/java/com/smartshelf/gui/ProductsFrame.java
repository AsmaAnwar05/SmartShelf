package com.smartshelf.gui;

import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductsFrame extends JFrame {

    private final ProductDAO productDAO = new ProductDAO();

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public ProductsFrame() {
        buildUI();
        loadProducts();
    }

    private void buildUI() {

        setTitle("SmartShelf - Products Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        main.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("Products Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(false);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        top.add(searchPanel, BorderLayout.EAST);

        model = new DefaultTableModel(
                new String[]{
                        "ID", "Product Name",
                        "Purchase Price", "Selling Price",
                        "Low Stock Threshold"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);

        JScrollPane scroll = new JScrollPane(table);

        JButton addButton = new JButton("Add Product");
        JButton updateButton = new JButton("Update Product");
        JButton deleteButton = new JButton("Delete Product");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setOpaque(false);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);

        main.add(top, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        searchButton.addActionListener(e ->
                searchProducts(searchField.getText())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadProducts();
        });
    }

    private void loadProducts() {
        model.setRowCount(0);

        List<Product> products = productDAO.findAll();

        for (Product p : products) {
            model.addRow(new Object[]{
                    p.getProductId(),
                    p.getProductName(),
                    p.getPurchasePrice(),
                    p.getOriginalSellingPrice(),
                    p.getLowStockThreshold()
            });
        }
    }

    private void searchProducts(String keyword) {

        model.setRowCount(0);

        List<Product> products = productDAO.search(keyword);

        for (Product p : products) {
            model.addRow(new Object[]{
                    p.getProductId(),
                    p.getProductName(),
                    p.getPurchasePrice(),
                    p.getOriginalSellingPrice(),
                    p.getLowStockThreshold()
            });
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
                this, fields, "Add Product",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {
            Product product = new Product(
                    0,
                    Integer.parseInt(threshold.getText().trim()),
                    name.getText().trim(),
                    new BigDecimal(purchase.getText().trim()),
                    new BigDecimal(selling.getText().trim())
            );

            if (productDAO.insert(product)) {
                JOptionPane.showMessageDialog(this,
                        "Product added successfully!");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Could not add product. Check database.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid numbers.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid product information: " + ex.getMessage());
        }
    }

    private void updateProduct() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a product first.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        Product old = productDAO.findById(id);

        if (old == null) {
            JOptionPane.showMessageDialog(this,
                    "Product not found.");
            return;
        }

        JTextField name = new JTextField(old.getProductName());
        JTextField purchase = new JTextField(
                old.getPurchasePrice().toString());
        JTextField selling = new JTextField(
                old.getOriginalSellingPrice().toString());
        JTextField threshold = new JTextField(
                String.valueOf(old.getLowStockThreshold()));

        Object[] fields = {
                "Product Name:", name,
                "Purchase Price:", purchase,
                "Selling Price:", selling,
                "Low Stock Threshold:", threshold
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Update Product",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {
            Product updated = new Product(
                    id,
                    Integer.parseInt(threshold.getText().trim()),
                    name.getText().trim(),
                    new BigDecimal(purchase.getText().trim()),
                    new BigDecimal(selling.getText().trim())
            );

            if (productDAO.update(updated)) {
                JOptionPane.showMessageDialog(this,
                        "Product updated successfully!");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Update failed.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid numbers.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage());
        }
    }

    private void deleteProduct() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a product first.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this product?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (productDAO.delete(id)) {
                JOptionPane.showMessageDialog(this,
                        "Product deleted successfully!");
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Delete failed. Product may have existing batches.");
            }
        }
    }
}
