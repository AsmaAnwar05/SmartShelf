
package com.smartshelf.model;

import java.math.BigDecimal;

public class Product {

    private int productId;
    private int userId;
    private int lowStockThreshold;
    private String productName;
    private BigDecimal purchasePrice;
    private BigDecimal originalSellingPrice;

    public Product() {
    }

    public Product(int productId, int lowStockThreshold,
                   String productName, BigDecimal purchasePrice,
                   BigDecimal originalSellingPrice) {
        this.productId = productId;
        this.lowStockThreshold = lowStockThreshold;
        this.productName = productName;
        this.purchasePrice = purchasePrice;
        this.originalSellingPrice = originalSellingPrice;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getOriginalSellingPrice() {
        return originalSellingPrice;
    }

    public void setOriginalSellingPrice(BigDecimal originalSellingPrice) {
        this.originalSellingPrice = originalSellingPrice;
    }
}
