// Constants.java
package com.rental.util;

public final class Constants {
    private Constants() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static final class UserRole {
        public static final String ADMIN = "ADMIN";
        public static final String CUSTOMER = "CUSTOMER";

        private UserRole() {
        }
    }

    public static final class VehicleStatus {
        public static final String AVAILABLE = "AVAILABLE";
        public static final String RENTED = "RENTED";
        public static final String MAINTENANCE = "MAINTENANCE";

        private VehicleStatus() {
        }
    }

    public static final class BookingStatus {
        public static final String PENDING = "PENDING";
        public static final String CONFIRMED = "CONFIRMED";
        public static final String ACTIVE = "ACTIVE";
        public static final String COMPLETED = "COMPLETED";
        public static final String CANCELLED = "CANCELLED";

        private BookingStatus() {
        }
    }

    public static final class PaymentStatus {
        public static final String PENDING = "PENDING";
        public static final String COMPLETED = "COMPLETED";
        public static final String FAILED = "FAILED";
        public static final String REFUNDED = "REFUNDED";

        private PaymentStatus() {
        }
    }

    public static final class PaymentMethod {
        public static final String CASH = "CASH";
        public static final String ONLINE = "ONLINE";

        private PaymentMethod() {
        }
    }

    public static final class PenaltyStatus {
        public static final String UNPAID = "UNPAID";
        public static final String PAID = "PAID";

        private PenaltyStatus() {
        }
    }

    public static final class Validation {
        public static final int MIN_USERNAME_LENGTH = 3;
        public static final int MIN_PASSWORD_LENGTH = 6;
        public static final int MIN_YEAR = 1990;
        public static final int MAX_YEAR = 2026;

        private Validation() {
        }
    }

    // Cancellation policy: >48h before = full refund, 24-48h = 50%, <24h = no
    // refund
    public static final class CancellationPolicy {
        public static final double FULL_REFUND_HOURS = 48.0;
        public static final double PARTIAL_REFUND_HOURS = 24.0;
        public static final double PARTIAL_REFUND_RATE = 0.50;

        private CancellationPolicy() {
        }
    }
}
