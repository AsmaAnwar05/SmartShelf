package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.CategoryDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;

import java.math.BigDecimal;
import java.util.List;

public class ProductService {

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;
    private final BatchDAO batchDAO;

    public ProductService() {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        batchDAO = new BatchDAO();
    }

    public ProductService(ProductDAO productDAO, CategoryDAO categoryDAO,
                          BatchDAO batchDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
        this.batchDAO = batchDAO;
    }

    public boolean addProduct(int categoryId, String name, String brand,
                              BigDecimal purchasePrice, BigDecimal sellingPrice,
                              int lowStockThreshold) {

        validateProduct(categoryId, name, purchasePrice,
                sellingPrice, lowStockThreshold);

        Product product = new Product();
        product.setCategoryId(categoryId);
        product.setProductName(name.trim());
        product.setBrand(brand == null ? "" : brand.trim());
        product.setPurchasePrice(purchasePrice);
        product.setOriginalSellingPrice(sellingPrice);
        product.setLowStockThreshold(lowStockThreshold);

        return productDAO.insert(product);
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    public Product getProductById(int productId) {
        return productDAO.findById(productId);
    }

    public List<Product> searchProducts(String keyword) {
        return productDAO.search(keyword == null ? "" : keyword.trim());
    }

    public List<Product> getProductsByCategory(int categoryId) {
        return productDAO.findByCategory(categoryId);
    }

    public boolean updateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }

        validateProduct(product.getCategoryId(), product.getProductName(),
                product.getPurchasePrice(), product.getOriginalSellingPrice(),
                product.getLowStockThreshold());

        if (productDAO.findById(product.getProductId()) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        return productDAO.update(product);
    }

    public boolean deleteProduct(int productId) {
        if (productDAO.findById(productId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        if (!batchDAO.findByProduct(productId).isEmpty()) {
            throw new IllegalStateException("Cannot delete a product while batches exist.");
        }

        return productDAO.delete(productId);
    }

    public int getAvailableStock(int productId) {
        if (productDAO.findById(productId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        return InventoryUtils.getAvailableStock(batchDAO.findByProduct(productId));
    }

    private void validateProduct(int categoryId, String name,
                                 BigDecimal purchasePrice,
                                 BigDecimal sellingPrice, int threshold) {

        if (categoryDAO.findById(categoryId) == null) {
            throw new IllegalArgumentException("Select an existing category.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }

        if (purchasePrice == null || purchasePrice.signum() < 0) {
            throw new IllegalArgumentException("Purchase price cannot be negative.");
        }

        if (sellingPrice == null || sellingPrice.signum() < 0) {
            throw new IllegalArgumentException("Selling price cannot be negative.");
        }

        if (threshold < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be negative.");
        }
    }
}
