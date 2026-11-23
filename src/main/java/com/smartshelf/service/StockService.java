package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.model.Batch;
import java.time.LocalDate;

public class StockService {

    private final BatchDAO batchDAO;

    public StockService() {
        batchDAO = new BatchDAO();
    }

    public StockService(BatchDAO batchDAO) {
        this.batchDAO = batchDAO;
    }

    public boolean stockIn(int batchId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Stock In quantity must be positive.");
        }

        Batch batch = getRequiredBatch(batchId);
        int newQuantity;

        try {
            newQuantity = Math.addExact(batch.getQuantity(), quantity);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Stock quantity is too large.");
        }

        return batchDAO.updateQuantity(batchId, newQuantity);
    }

    public boolean stockOut(int batchId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Stock Out quantity must be positive.");
        }

        Batch batch = getRequiredBatch(batchId);

        if (batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Expired batch cannot be used for Stock Out.");
        }

        if (quantity > batch.getQuantity()) {
            throw new IllegalArgumentException("Stock Out cannot exceed available quantity.");
        }

        return batchDAO.updateQuantity(batchId, batch.getQuantity() - quantity);
    }

    public boolean adjustStock(int batchId, int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }

        getRequiredBatch(batchId);

        return batchDAO.updateQuantity(batchId, newQuantity);
    }

    private Batch getRequiredBatch(int batchId) {
        Batch batch = batchDAO.findById(batchId);

        if (batch == null) {
            throw new IllegalArgumentException("Batch not found.");
        }

        return batch;
    }
}
