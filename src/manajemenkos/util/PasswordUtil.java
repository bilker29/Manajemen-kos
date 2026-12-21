package manajemenkos.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hash(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("Kata sandi tidak boleh null.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }

    public static boolean verify(String plainText, String expectedHash) {
        if (plainText == null || expectedHash == null) {
            return false;
        }
        return hash(plainText).equalsIgnoreCase(expectedHash.trim());
    }
}
