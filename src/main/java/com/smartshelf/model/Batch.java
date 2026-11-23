
package com.smartshelf.model;

import java.time.LocalDate;

public class Batch {

    private int batchId;
    private int productId;
    private int quantity;

    private String batchNumber;
    private LocalDate expiryDate;

    public Batch() {
    }

    public Batch(int batchId, int productId, int quantity,
                 String batchNumber, LocalDate expiryDate) {

        this.batchId = batchId;
        this.productId = productId;
        this.quantity = quantity;
        this.batchNumber = batchNumber;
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
