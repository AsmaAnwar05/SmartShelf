package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;

import java.time.LocalDate;
import java.util.List;

public class BatchService {

    private final BatchDAO batchDAO;
    private final ProductDAO productDAO;

    public BatchService() {
        batchDAO = new BatchDAO();
        productDAO = new ProductDAO();
    }

    public BatchService(BatchDAO batchDAO, ProductDAO productDAO) {
        this.batchDAO = batchDAO;
        this.productDAO = productDAO;
    }

    public boolean addBatch(int productId, String batchNumber,
                            int quantity, LocalDate expiryDate) {
        if (productDAO.findById(productId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        if (batchNumber == null || batchNumber.trim().isEmpty()
                || quantity < 0 || expiryDate == null) {
            throw new IllegalArgumentException("Enter valid batch information.");
        }

        Batch batch = new Batch();
        batch.setProductId(productId);
        batch.setBatchNumber(batchNumber.trim());
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiryDate);
        return batchDAO.insert(batch);
    }

    public Batch getBatchById(int batchId) {
        Batch batch = batchDAO.findById(batchId);
        if (batch == null || batch.getExpiryDate().isBefore(LocalDate.now())) {
            return null;
        }
        return batch;
    }

    // Expired batches are not returned to the GUI.
    public List<Batch> getBatchesByProduct(int productId) {
        return batchDAO.findAvailableByProduct(productId);
    }

    public List<Batch> getAvailableBatches(int productId) {
        return batchDAO.findAvailableByProduct(productId);
    }

    public boolean updateBatch(Batch batch) {
        if (batch == null || batchDAO.findById(batch.getBatchId()) == null) {
            return false;
        }
        return batchDAO.update(batch);
    }

    public boolean deleteBatch(int batchId) {
        Batch batch = batchDAO.findById(batchId);
        if (batch == null || batch.getQuantity() != 0) {
            return false;
        }
        return batchDAO.delete(batchId);
    }
}
