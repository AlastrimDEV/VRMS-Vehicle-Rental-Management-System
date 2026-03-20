// ValidationUtil.java
package com.rental.util;

import com.rental.exception.ValidationException;

import static com.rental.util.Constants.Validation.*;

public final class ValidationUtil {
    private ValidationUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " cannot be null");
        }
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
    }

    public static void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive");
        }
    }

    public static void validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive");
        }
    }

    public static void validateEmail(String email) {
        validateNotEmpty(email, "Email");
        if (!isValidEmailFormat(email)) {
            throw new ValidationException("Invalid email format");
        }
    }

    public static void validateUsername(String username) {
        validateNotEmpty(username, "Username");
        if (username.length() < MIN_USERNAME_LENGTH) {
            throw new ValidationException("Username must be at least " + MIN_USERNAME_LENGTH + " characters");
        }
    }

    public static void validatePassword(String password) {
        validateNotEmpty(password, "Password");
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }

    public static void validateYear(int year) {
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new ValidationException("Year must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
    }

    public static void validateDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        validateNotNull(startDate, "Start date");
        validateNotNull(endDate, "End date");
        
        if (startDate.isBefore(java.time.LocalDate.now())) {
            throw new ValidationException("Start date cannot be in the past");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        if (startDate.equals(endDate)) {
            throw new ValidationException("Rental period must be at least 1 day");
        }
    }

    private static boolean isValidEmailFormat(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}
