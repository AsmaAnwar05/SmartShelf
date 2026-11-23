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

        validate(productId, batchNumber, quantity, expiryDate);

        for (Batch batch : batchDAO.findByProduct(productId)) {
            if (batch.getBatchNumber().equalsIgnoreCase(batchNumber.trim())) {
                throw new IllegalArgumentException("Batch number already exists for this product.");
            }
        }

        Batch batch = new Batch();
        batch.setProductId(productId);
        batch.setBatchNumber(batchNumber.trim());
        batch.setQuantity(quantity);
        batch.setExpiryDate(expiryDate);

        return batchDAO.insert(batch);
    }

    public Batch getBatchById(int batchId) {
        return batchDAO.findById(batchId);
    }

    public List<Batch> getBatchesByProduct(int productId) {
        return batchDAO.findByProduct(productId);
    }

    public List<Batch> getAvailableBatches(int productId) {
        return batchDAO.findAvailableByProduct(productId);
    }

    public boolean updateBatch(Batch batch) {
        if (batch == null) {
            throw new IllegalArgumentException("Batch is required.");
        }

        if (batchDAO.findById(batch.getBatchId()) == null) {
            throw new IllegalArgumentException("Batch not found.");
        }

        validate(batch.getProductId(), batch.getBatchNumber(),
                batch.getQuantity(), batch.getExpiryDate());

        for (Batch existing : batchDAO.findByProduct(batch.getProductId())) {
            if (existing.getBatchId() != batch.getBatchId()
                    && existing.getBatchNumber().equalsIgnoreCase(
                    batch.getBatchNumber().trim())) {
                throw new IllegalArgumentException("Batch number already exists for this product.");
            }
        }

        return batchDAO.update(batch);
    }

    public boolean deleteBatch(int batchId) {
        Batch batch = batchDAO.findById(batchId);

        if (batch == null) {
            throw new IllegalArgumentException("Batch not found.");
        }

        if (batch.getQuantity() != 0) {
            throw new IllegalStateException("Batch can be deleted only when quantity is zero.");
        }

        return batchDAO.delete(batchId);
    }

    private void validate(int productId, String number,
                          int quantity, LocalDate expiryDate) {

        if (productDAO.findById(productId) == null) {
            throw new IllegalArgumentException("Select an existing product.");
        }

        if (number == null || number.trim().isEmpty()) {
            throw new IllegalArgumentException("Batch number cannot be empty.");
        }

        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date is required.");
        }
    }
}
