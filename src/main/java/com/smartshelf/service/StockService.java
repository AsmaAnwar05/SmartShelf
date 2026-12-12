
package com.smartshelf.service;

import com.smartshelf.config.UserSession;
import com.smartshelf.dao.BatchDAO;
import com.smartshelf.model.Batch;

import java.time.LocalDate;

public class StockService {

    private final BatchDAO batchDAO = new BatchDAO();

    public boolean stockIn(int batchId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Enter a positive quantity.");
        }

        int userId = UserSession.getUserId();
        Batch batch = getBatch(batchId, userId);

        return batchDAO.updateQuantity(
                batchId, batch.getQuantity() + quantity, userId);
    }

    public boolean stockOut(int batchId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Enter a positive quantity.");
        }

        int userId = UserSession.getUserId();
        Batch batch = getBatch(batchId, userId);

        if (batch.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Expired batch cannot be used for Stock Out.");
        }

        if (quantity > batch.getQuantity()) {
            throw new IllegalArgumentException(
                    "Not enough available stock.");
        }

        return batchDAO.updateQuantity(
                batchId, batch.getQuantity() - quantity, userId);
    }

    public boolean adjustStock(int batchId, int newQuantity) {

        if (newQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        int userId = UserSession.getUserId();
        getBatch(batchId, userId);

        return batchDAO.updateQuantity(batchId, newQuantity, userId);
    }

    public int getAvailableStockForProduct(int productId) {

        int total = 0;

        for (Batch batch : batchDAO.findAvailableByProduct(
                productId, UserSession.getUserId())) {
            total += batch.getQuantity();
        }

        return total;
    }

    private Batch getBatch(int batchId, int userId) {

        Batch batch = batchDAO.findById(batchId, userId);

        if (batch == null) {
            throw new IllegalArgumentException("Batch not found.");
        }

        return batch;
    }
}
