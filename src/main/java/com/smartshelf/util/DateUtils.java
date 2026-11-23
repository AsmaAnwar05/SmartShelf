
package com.smartshelf.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    private DateUtils() {
    }

    public static LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Date is required.");
        }

        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid date. Use yyyy-MM-dd.", ex);
        }
    }

    public static long daysBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "Both dates are required.");
        }

        return ChronoUnit.DAYS.between(from, to);
    }

    public static boolean isExpired(LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Expiry date is required.");
        }

        return expiryDate.isBefore(LocalDate.now());
    }

    public static boolean isExpiringSoon(
            LocalDate expiryDate, int warningDays) {

        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Expiry date is required.");
        }

        if (warningDays < 0) {
            throw new IllegalArgumentException(
                    "Warning days cannot be negative.");
        }

        LocalDate today = LocalDate.now();

        return !expiryDate.isBefore(today)
                && !expiryDate.isAfter(today.plusDays(warningDays));
    }
}
