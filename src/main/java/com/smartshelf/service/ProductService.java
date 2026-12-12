
package com.smartshelf.service;

import com.smartshelf.config.UserSession;
import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();
    private final BatchDAO batchDAO = new BatchDAO();

    public boolean addProduct(String name, BigDecimal purchasePrice,
                              BigDecimal sellingPrice, int threshold) {

        validateProduct(name, purchasePrice, sellingPrice, threshold);

        Product product = new Product();
        product.setUserId(UserSession.getUserId());
        product.setProductName(name.trim());
        product.setPurchasePrice(purchasePrice);
        product.setOriginalSellingPrice(sellingPrice);
        product.setLowStockThreshold(threshold);

        return productDAO.insert(product);
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll(UserSession.getUserId());
    }

    public Product getProductById(int productId) {
        return productDAO.findById(productId, UserSession.getUserId());
    }

    public boolean updateProduct(Product product) {
        if (product == null) return false;

        int userId = UserSession.getUserId();

        validateProduct(product.getProductName(),
                product.getPurchasePrice(),
                product.getOriginalSellingPrice(),
                product.getLowStockThreshold());

        Product existing = productDAO.findById(product.getProductId(), userId);

        if (existing == null) return false;

        product.setUserId(userId);
        return productDAO.update(product);
    }

    public boolean deleteProduct(int productId) {
        int userId = UserSession.getUserId();

        if (!batchDAO.findByProduct(productId, userId).isEmpty()) {
            throw new IllegalStateException("Delete batches first.");
        }

        return productDAO.delete(productId, userId);
    }

    public int getAvailableStock(int productId) {
        return InventoryUtils.getAvailableStock(
                batchDAO.findAvailableByProduct(
                        productId, UserSession.getUserId()));
    }

    public List<Product> getExpiringSoonProducts() {
        List<Product> result = new ArrayList<>();

        for (Product product : getAllProducts()) {
            for (Batch batch : batchDAO.findAvailableByProduct(
                    product.getProductId(), UserSession.getUserId())) {

                if (InventoryUtils.isExpiringSoon(batch.getExpiryDate())) {
                    result.add(product);
                    break;
                }
            }
        }
        return result;
    }

    public List<Product> getLowStockProducts() {
        List<Product> result = new ArrayList<>();

        for (Product product : getAllProducts()) {
            int stock = getAvailableStock(product.getProductId());

            if (stock <= product.getLowStockThreshold()) {
                result.add(product);
            }
        }
        return result;
    }

    private void validateProduct(String name, BigDecimal purchase,
                                 BigDecimal selling, int threshold) {

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name is required.");

        if (purchase == null || purchase.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Invalid purchase price.");

        if (selling == null || selling.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Invalid selling price.");

        if (threshold < 0)
            throw new IllegalArgumentException("Invalid stock threshold.");
    }
}
