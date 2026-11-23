
package com.smartshelf.util;

import java.math.BigDecimal;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidPassword(char[] password) {
        return password != null && password.length >= 8;
    }

    public static boolean isNonNegative(BigDecimal value) {
        return value != null
                && value.compareTo(BigDecimal.ZERO) >= 0;
    }

    public static boolean isPositive(int value) {
        return value > 0;
    }
}
