package com.smartshelf.service;

import com.smartshelf.dao.BatchDAO;
import com.smartshelf.dao.NotificationDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Notification;
import com.smartshelf.model.Product;
import com.smartshelf.util.InventoryUtils;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    private final NotificationDAO notificationDAO;
    private final ProductDAO productDAO;
    private final BatchDAO batchDAO;

    public NotificationService() {
        notificationDAO = new NotificationDAO();
        productDAO = new ProductDAO();
        batchDAO = new BatchDAO();
    }

    public NotificationService(NotificationDAO notificationDAO,
                                ProductDAO productDAO, BatchDAO batchDAO) {
        this.notificationDAO = notificationDAO;
        this.productDAO = productDAO;
        this.batchDAO = batchDAO;
    }

    public void checkExpiryAlerts() {
        List<Notification> existingNotifications =
                new ArrayList<>(notificationDAO.findAll());

        for (Product product : productDAO.findAll()) {
            for (Batch batch : batchDAO.findByProduct(product.getProductId())) {
                String identity = product.getProductName()
                        + " - Batch " + batch.getBatchNumber();

                if (InventoryUtils.isExpired(batch.getExpiryDate())) {
                    String message = "[EXPIRED] " + identity + " has expired.";
                    addIfMissing(existingNotifications, message, "[EXPIRED]", identity);

                } else if (InventoryUtils.isExpiringSoon(batch.getExpiryDate())) {
                    int days = InventoryUtils.getRemainingDays(batch.getExpiryDate());
                    String message = "[EXPIRING SOON] " + identity
                            + " expires in " + days + " days.";
                    addIfMissing(existingNotifications, message,
                            "[EXPIRING SOON]", identity);
                }
            }
        }
    }

    public void checkLowStockAlerts() {
        List<Notification> existingNotifications =
                new ArrayList<>(notificationDAO.findAll());

        for (Product product : productDAO.findAll()) {
            int availableQuantity = InventoryUtils.getAvailableStock(
                    batchDAO.findByProduct(product.getProductId()));

            if (availableQuantity <= product.getLowStockThreshold()) {
                String message = "[LOW STOCK] " + product.getProductName()
                        + " has only " + availableQuantity + " units remaining.";

                addIfMissing(existingNotifications, message,
                        "[LOW STOCK]", product.getProductName());
            }
        }
    }

    public List<Notification> getNotifications() {
        return notificationDAO.findAll();
    }

    private void addIfMissing(List<Notification> existingNotifications,
                              String message, String prefix, String identity) {

        for (Notification notification : existingNotifications) {
            String oldMessage = notification.getMessage();

            if (oldMessage != null && oldMessage.startsWith(prefix)
                    && oldMessage.contains(identity)) {
                return;
            }
        }

        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());

        if (notificationDAO.insert(notification)) {
            existingNotifications.add(notification);
        }
    }
}
