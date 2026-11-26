package com.smartshelf.model;

/**
 * Plain data model representing an expiry-based discount rule for a product.
 */
public class DiscountRule {

    private int ruleId;
    private int productId;
    private int remainingDaysThreshold;
    private double discountPercent;

    public DiscountRule() {
    }

    public DiscountRule(int ruleId, int productId, int remainingDaysThreshold, double discountPercent) {
        this.ruleId = ruleId;
        this.productId = productId;
        this.remainingDaysThreshold = remainingDaysThreshold;
        this.discountPercent = discountPercent;
    }

    public int getRuleId() {
        return ruleId;
    }

    public void setRuleId(int ruleId) {
        this.ruleId = ruleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getRemainingDaysThreshold() {
        return remainingDaysThreshold;
    }

    public void setRemainingDaysThreshold(int remainingDaysThreshold) {
        this.remainingDaysThreshold = remainingDaysThreshold;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }
}
