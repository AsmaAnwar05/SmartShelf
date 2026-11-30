
package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductService {

    private final ProductDAO productDAO;
    private final BatchDAO batchDAO;

    public ProductService() {
        productDAO = new ProductDAO();
        batchDAO = new BatchDAO();
    }

    public ProductService(ProductDAO productDAO, BatchDAO batchDAO) {
        this.productDAO = productDAO;
        this.batchDAO = batchDAO;
    }

    public boolean addProduct(String name,
                              BigDecimal purchasePrice,
                              BigDecimal sellingPrice,
                              int lowStockThreshold) {

        validateProduct(name, purchasePrice, sellingPrice, lowStockThreshold);

        Product product = new Product();
        product.setProductName(name.trim());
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

    public boolean updateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }

        validateProduct(
                product.getProductName(),
                product.getPurchasePrice(),
                product.getOriginalSellingPrice(),
                product.getLowStockThreshold()
        );

        if (productDAO.findById(product.getProductId()) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        return productDAO.update(product);
    }

    public boolean deleteProduct(int productId) {
        if (!batchDAO.findByProduct(productId).isEmpty()) {
            throw new IllegalStateException("Delete product batches first.");
        }

        return productDAO.delete(productId);
    }

    public int getAvailableStock(int productId) {
        return InventoryUtils.getAvailableStock(
                batchDAO.findAvailableByProduct(productId)
        );
    }

    // Products having at least one batch expiring within 7 days.
    public List<Product> getExpiringSoonProducts() {
        List<Product> result = new ArrayList<>();

        for (Product product : productDAO.findAll()) {
            for (Batch batch : batchDAO.findAvailableByProduct(
                    product.getProductId())) {

                if (InventoryUtils.isExpiringSoon(batch.getExpiryDate())) {
                    result.add(product);
                    break;
                }
            }
        }

        return result;
    }

    // Products whose available stock is at or below the threshold.
    public List<Product> getLowStockProducts() {
        List<Product> result = new ArrayList<>();

        for (Product product : productDAO.findAll()) {
            int quantity = InventoryUtils.getAvailableStock(
                    batchDAO.findAvailableByProduct(product.getProductId())
            );

            if (quantity <= product.getLowStockThreshold()) {
                result.add(product);
            }
        }

        return result;
    }

    private void validateProduct(String name,
                                 BigDecimal purchasePrice,
                                 BigDecimal sellingPrice,
                                 int threshold) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (purchasePrice == null ||
                purchasePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid purchase price.");
        }

        if (sellingPrice == null ||
                sellingPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid selling price.");
        }

        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative.");
        }
    }
}
