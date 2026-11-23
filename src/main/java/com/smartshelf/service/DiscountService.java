package com.smartshelf.service;

import com.smartshelf.dao.DiscountRuleDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.DiscountRule;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class DiscountService {

    private final DiscountRuleDAO ruleDAO;
    private final ProductDAO productDAO;

    public DiscountService() {
        ruleDAO = new DiscountRuleDAO();
        productDAO = new ProductDAO();
    }

    public DiscountService(DiscountRuleDAO ruleDAO, ProductDAO productDAO) {
        this.ruleDAO = ruleDAO;
        this.productDAO = productDAO;
    }

    public boolean addDiscountRule(int productId, int remainingDays,
                                   double percent) {

        validate(productId, remainingDays, percent);

        DiscountRule rule = new DiscountRule();
        rule.setProductId(productId);
        rule.setRemainingDaysThreshold(remainingDays);
        rule.setDiscountPercent(percent);

        return ruleDAO.insert(rule);
    }

    public List<DiscountRule> getRules(int productId) {
        return ruleDAO.findByProduct(productId);
    }

    public boolean updateDiscountRule(DiscountRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Discount rule is required.");
        }

        validate(rule.getProductId(), rule.getRemainingDaysThreshold(),
                rule.getDiscountPercent());

        return ruleDAO.update(rule);
    }

    public boolean deleteDiscountRule(int ruleId) {
        return ruleDAO.delete(ruleId);
    }

    public double calculateDiscountPercent(int productId, LocalDate expiryDate) {
        if (expiryDate == null || expiryDate.isBefore(LocalDate.now())) {
            return 0.0;
        }

        long remainingDays = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        double selectedPercent = 0.0;
        int selectedThreshold = Integer.MAX_VALUE;

        for (DiscountRule rule : ruleDAO.findByProduct(productId)) {
            int threshold = rule.getRemainingDaysThreshold();

            if (threshold >= remainingDays && threshold < selectedThreshold) {
                selectedThreshold = threshold;
                selectedPercent = rule.getDiscountPercent();
            }
        }

        return selectedPercent;
    }

    public BigDecimal calculateDiscountedPrice(BigDecimal originalPrice,
                                                double discountPercent) {

        if (originalPrice == null || originalPrice.signum() < 0) {
            throw new IllegalArgumentException("Original price must be non-negative.");
        }

        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100.");
        }

        BigDecimal discount = BigDecimal.valueOf(discountPercent)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        BigDecimal finalPrice = originalPrice.multiply(BigDecimal.ONE.subtract(discount));

        return finalPrice.setScale(2, RoundingMode.HALF_UP);
    }

    private void validate(int productId, int days, double percent) {
        if (productDAO.findById(productId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        if (days < 0) {
            throw new IllegalArgumentException("Remaining days cannot be negative.");
        }

        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
        }
    }
}
