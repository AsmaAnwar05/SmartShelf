package com.smartshelf.model;

import java.math.BigDecimal;

/**
 * Plain data model representing a product in inventory.
 */
public class Product {

    private int productId;
    private int categoryId;
    private int lowStockThreshold;
    private String productName;
    private String brand;
    private BigDecimal purchasePrice;
    private BigDecimal originalSellingPrice;

    public Product() {
    }

    public Product(int productId, int categoryId, String productName, String brand,
                   BigDecimal purchasePrice, BigDecimal originalSellingPrice, int lowStockThreshold) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.productName = productName;
        this.brand = brand;
        this.purchasePrice = purchasePrice;
        this.originalSellingPrice = originalSellingPrice;
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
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

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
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
