
package com.smartshelf.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHasher {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(char[] value) {
        if (value == null) {
            throw new IllegalArgumentException("Value is required.");
        }

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);

        byte[] derived = derive(value, salt, ITERATIONS);

        return ITERATIONS + ":"
                + Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(derived);
    }

    public static boolean verify(char[] value, String stored) {
        if (value == null || stored == null) {
            return false;
        }

        try {
            String[] parts = stored.split(":");

            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);

            byte[] actual = derive(value, salt, iterations);

            return MessageDigest.isEqual(expected, actual);

        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] derive(
            char[] value, byte[] salt, int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                value, salt, iterations, KEY_LENGTH);

        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Could not hash credential.", ex);

        } finally {
            spec.clearPassword();
        }
    }
}
