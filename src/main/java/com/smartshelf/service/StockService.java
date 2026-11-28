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
            throw new IllegalArgumentException("Enter a positive quantity.");
        }

        Batch batch = getBatch(batchId);
        return batchDAO.updateQuantity(batchId, batch.getQuantity() + quantity);
    }

    public boolean stockOut(int batchId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Enter a positive quantity.");
        }

        Batch batch = getBatch(batchId);

        if (batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Expired batch cannot be used.");
        }
        if (quantity > batch.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock.");
        }

        return batchDAO.updateQuantity(batchId, batch.getQuantity() - quantity);
    }

    private Batch getBatch(int batchId) {
        Batch batch = batchDAO.findById(batchId);
        if (batch == null || batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Batch not found.");
        }
        return batch;
    }
}
