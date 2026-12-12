
package com.smartshelf.service;

import com.smartshelf.config.UserSession;
import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;

import java.util.List;

public class DashboardService {

    private final ProductDAO productDAO = new ProductDAO();
    private final BatchDAO batchDAO = new BatchDAO();

    private List<Product> getProducts() {
        return productDAO.findAll(UserSession.getUserId());
    }

    public int getTotalProducts() {
        return getProducts().size();
    }

    public int getTotalStock() {

        int total = 0;

        for (Product product : getProducts()) {
            total += InventoryUtils.getAvailableStock(
                    batchDAO.findAvailableByProduct(
                            product.getProductId(),
                            UserSession.getUserId()));
        }

        return total;
    }

    public int getLowStockCount() {

        int count = 0;

        for (Product product : getProducts()) {

            int stock = InventoryUtils.getAvailableStock(
                    batchDAO.findAvailableByProduct(
                            product.getProductId(),
                            UserSession.getUserId()));

            if (stock <= product.getLowStockThreshold()) {
                count++;
            }
        }

        return count;
    }

    public int getExpiringSoonCount() {

        int count = 0;

        for (Product product : getProducts()) {

            for (Batch batch : batchDAO.findAvailableByProduct(
                    product.getProductId(),
                    UserSession.getUserId())) {

                if (InventoryUtils.isExpiringSoon(
                        batch.getExpiryDate())) {
                    count++;
                }
            }
        }

        return count;
    }

    public int getExpiredBatchCount() {

        int count = 0;

        for (Product product : getProducts()) {

            for (Batch batch : batchDAO.findByProduct(
                    product.getProductId(),
                    UserSession.getUserId())) {

                if (InventoryUtils.isExpired(batch.getExpiryDate())) {
                    count++;
                }
            }
        }

        return count;
    }
}
