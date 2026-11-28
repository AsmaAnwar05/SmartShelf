package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;

public class DashboardService {

    private final ProductDAO productDAO;
    private final BatchDAO batchDAO;

    public DashboardService() {
        productDAO = new ProductDAO();
        batchDAO = new BatchDAO();
    }

    public DashboardService(ProductDAO productDAO, BatchDAO batchDAO) {
        this.productDAO = productDAO;
        this.batchDAO = batchDAO;
    }

    public int getTotalProducts() {
        return productDAO.findAll().size();
    }

    public int getTotalStock() {
        int total = 0;
        for (Product product : productDAO.findAll()) {
            total += InventoryUtils.getAvailableStock(
                    batchDAO.findAvailableByProduct(product.getProductId()));
        }
        return total;
    }

    public int getLowStockCount() {
        int count = 0;
        for (Product product : productDAO.findAll()) {
            int stock = InventoryUtils.getAvailableStock(
                    batchDAO.findAvailableByProduct(product.getProductId()));
            if (stock <= product.getLowStockThreshold()) {
                count++;
            }
        }
        return count;
    }

    public int getExpiringSoonCount() {
        int count = 0;
        for (Product product : productDAO.findAll()) {
            for (Batch batch : batchDAO.findAvailableByProduct(product.getProductId())) {
                if (InventoryUtils.isExpiringSoon(batch.getExpiryDate())) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getExpiredBatchCount() {
        // Expired batches are intentionally not displayed in this project.
        return 0;
    }
}
