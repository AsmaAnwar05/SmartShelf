
package com.smartshelf.service;

import com.smartshelf.config.UserSession;
import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;

import java.time.LocalDate;
import java.util.List;

public class BatchService {

    private final BatchDAO batchDAO = new BatchDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public boolean addBatch(int productId, String batchNumber,
                            int quantity, LocalDate expiryDate) {

        int userId = UserSession.getUserId();

        if (productDAO.findById(productId, userId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        if (batchNumber == null || batchNumber.isBlank()
                || quantity < 0 || expiryDate == null) {
            throw new IllegalArgumentException(
                    "Enter valid batch information.");
        }

        Batch batch = new Batch();
        batch.setProductId(productId);
        batch.setBatchNumber(batchNumber.trim());
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiryDate);

        return batchDAO.insert(batch, userId);
    }

    public Batch getBatchById(int batchId) {
        return batchDAO.findById(batchId, UserSession.getUserId());
    }

    public List<Batch> getBatchesByProduct(int productId) {
        return batchDAO.findByProduct(
                productId, UserSession.getUserId());
    }

    public List<Batch> getAvailableBatches(int productId) {
        return batchDAO.findAvailableByProduct(
                productId, UserSession.getUserId());
    }

    public boolean updateBatch(Batch batch) {

        int userId = UserSession.getUserId();

        if (batch == null || batch.getBatchNumber() == null
                || batch.getBatchNumber().isBlank()
                || batch.getExpiryDate() == null) {
            throw new IllegalArgumentException("Invalid batch information.");
        }

        Batch existing = batchDAO.findById(batch.getBatchId(), userId);

        if (existing == null) {
            return false;
        }

        if (productDAO.findById(batch.getProductId(), userId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        // Stock quantity is managed only by StockService.
        batch.setQuantity(existing.getQuantity());

        return batchDAO.update(batch, userId);
    }

    public boolean deleteBatch(int batchId) {

        int userId = UserSession.getUserId();
        Batch batch = batchDAO.findById(batchId, userId);

        if (batch == null) {
            return false;
        }

        if (batch.getQuantity() != 0) {
            throw new IllegalStateException(
                    "Only zero-quantity batches can be deleted.");
        }

        return batchDAO.delete(batchId, userId);
    }
}
