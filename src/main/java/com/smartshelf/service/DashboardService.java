package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;

import java.time.LocalDate;

public class DashboardService {

    private final ProductDAO productDAO;
    private final BatchDAO batchDAO;
    private final DiscountService discountService;

    public DashboardService() {
        productDAO = new ProductDAO();
        batchDAO = new BatchDAO();
        discountService = new DiscountService();
    }

    public DashboardService(ProductDAO productDAO, BatchDAO batchDAO,
                            DiscountService discountService) {
        this.productDAO = productDAO;
        this.batchDAO = batchDAO;
        this.discountService = discountService;
    }

    public int getTotalProducts() {
        return productDAO.findAll().size();
    }

    public int getTotalStock() {
        int total = 0;

        for (Product product : productDAO.findAll()) {
            total += InventoryUtils.getAvailableStock(
                    batchDAO.findByProduct(product.getProductId()));
        }

        return total;
    }

    public int getLowStockCount() {
        int count = 0;

        for (Product product : productDAO.findAll()) {
            int availableQuantity = InventoryUtils.getAvailableStock(
                    batchDAO.findByProduct(product.getProductId()));

            if (availableQuantity <= product.getLowStockThreshold()) {
                count++;
            }
        }

        return count;
    }

    public int getExpiringSoonCount() {
        int count = 0;

        for (Product product : productDAO.findAll()) {
            for (Batch batch : batchDAO.findByProduct(product.getProductId())) {
                if (InventoryUtils.isExpiringSoon(batch.getExpiryDate())) {
                    count++;
                }
            }
        }

        return count;
    }

    public int getExpiredBatchCount() {
        int count = 0;

        for (Product product : productDAO.findAll()) {
            for (Batch batch : batchDAO.findByProduct(product.getProductId())) {
                if (InventoryUtils.isExpired(batch.getExpiryDate())) {
                    count++;
                }
            }
        }

        return count;
    }

    public int getDiscountedProductCount() {
        LocalDate today = LocalDate.now();
        int count = 0;

        for (Product product : productDAO.findAll()) {
            boolean hasDiscount = false;

            for (Batch batch : batchDAO.findByProduct(product.getProductId())) {
                if (!batch.getExpiryDate().isBefore(today)
                        && batch.getQuantity() > 0
                        && discountService.calculateDiscountPercent(
                        product.getProductId(), batch.getExpiryDate()) > 0) {
                    hasDiscount = true;
                    break;
                }
            }

            if (hasDiscount) {
                count++;
            }
        }

        return count;
    }
}
