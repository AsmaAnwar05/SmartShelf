package com.smartshelf.util;

import com.smartshelf.model.Batch;
import java.time.LocalDate;
import java.util.List;

public class InventoryUtils {

    private static final int WARNING_DAYS = 7;

    public static int getAvailableStock(List<Batch> batches) {
        int total = 0;
        LocalDate today = LocalDate.now();

        for (Batch batch : batches) {
            if (batch.getExpiryDate() != null
                    && !batch.getExpiryDate().isBefore(today)) {
                total += batch.getQuantity();
            }
        }

        return total;
    }

    public static boolean isExpired(LocalDate expiryDate) {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public static boolean isExpiringSoon(LocalDate expiryDate) {
        if (expiryDate == null) {
            return false;
        }

        LocalDate today = LocalDate.now();
        return !expiryDate.isBefore(today)
                && !expiryDate.isAfter(today.plusDays(WARNING_DAYS));
    }

    public static int getRemainingDays(LocalDate expiryDate) {
        if (expiryDate == null) {
            return -1;
        }

        return (int) java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.now(), expiryDate);
    }
}
