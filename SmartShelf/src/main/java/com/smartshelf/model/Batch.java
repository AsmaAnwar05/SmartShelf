package com.smartshelf.model;

import java.time.LocalDate;

/**
 * Plain data model representing a product batch with quantity and expiry date.
 */
public class Batch {

    private int batchId;
    private int productId;
    private int quantity;
    private String batchNumber;
    private LocalDate expiryDate;

    public Batch() {
    }

    public Batch(int batchId, int productId, String batchNumber, int quantity, LocalDate expiryDate) {
        this.batchId = batchId;
        this.productId = productId;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
}
