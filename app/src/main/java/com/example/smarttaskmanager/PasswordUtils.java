package com.example.smarttaskmanager;

import java.security.MessageDigest;

/**
 * PasswordUtils.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * Provides:
 *   sha256()           – hashes a password with SHA-256 (passwords never stored as plain text)
 *   validatePassword() – enforces five complexity rules before creating/changing a password
 *
 * Password rules:
 *   1. Minimum 8 characters
 *   2. At least one uppercase letter  (A–Z)
 *   3. At least one lowercase letter  (a–z)
 *   4. At least one digit             (0–9)
 *   5. At least one special character (!@#$%^&*…)
 */
public class PasswordUtils {

    /** Returns SHA-256 hex digest of plainText. Passwords are NEVER stored as plain text. */
    public static String sha256(String plainText) {
        try {
            MessageDigest d = MessageDigest.getInstance("SHA-256");
            byte[] b = d.digest(plainText.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { e.printStackTrace(); return ""; }
    }

    /** Validates the five complexity rules. Returns a ValidationResult. */
    public static ValidationResult validatePassword(String pw) {
        if (pw == null || pw.length() < 8)
            return new ValidationResult(false, "Password must be at least 8 characters long.");
        if (!pw.matches(".*[A-Z].*"))
            return new ValidationResult(false, "Password must contain at least one uppercase letter (A–Z).");
        if (!pw.matches(".*[a-z].*"))
            return new ValidationResult(false, "Password must contain at least one lowercase letter (a–z).");
        if (!pw.matches(".*[0-9].*"))
            return new ValidationResult(false, "Password must contain at least one digit (0–9).");
        if (!pw.matches(".*[!@#$%^&*()\\-_=+\\[\\]{};:'\",.<>?/\\\\|`~].*"))
            return new ValidationResult(false, "Password must contain at least one special character (e.g. !@#$%).");
        return new ValidationResult(true, "");
    }

    /** Wraps the result of validatePassword(). */
    public static class ValidationResult {
        public final boolean isValid;
        public final String  errorMessage;
        public ValidationResult(boolean v, String m) { isValid = v; errorMessage = m; }
    }
}
