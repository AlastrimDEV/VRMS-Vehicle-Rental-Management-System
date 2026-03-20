// BookingService.java
package com.rental.service;

import com.rental.dao.BookingDAO;
import com.rental.dao.PaymentDAO;
import com.rental.dao.PenaltyDAO;
import com.rental.dao.VehicleDAO;
import com.rental.exception.BusinessException;
import com.rental.exception.DatabaseException;
import com.rental.model.Booking;
import com.rental.model.Payment;
import com.rental.model.Penalty;
import com.rental.model.Vehicle;
import com.rental.util.Constants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class BookingService {
    private final BookingDAO bookingDAO;
    private final VehicleDAO vehicleDAO;
    private final PaymentDAO paymentDAO;
    private final PenaltyDAO penaltyDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.vehicleDAO = new VehicleDAO();
        this.paymentDAO = new PaymentDAO();
        this.penaltyDAO = new PenaltyDAO();
    }

    // ── Create booking ────────────────────────────────────────────────────────
    public Booking createBooking(int userId, int vehicleId, LocalDate start, LocalDate end, String notes,
            String paymentMethod) {
        if (start == null || end == null)
            throw new BusinessException("Dates must not be null.");
        if (!end.isAfter(start) && !end.equals(start))
            throw new BusinessException("End date must be on or after start date.");
        if (start.isBefore(LocalDate.now()))
            throw new BusinessException("Start date cannot be in the past.");
        if (paymentMethod == null || paymentMethod.isBlank())
            throw new BusinessException("Payment method is required.");

        try {
            List<Booking> activeBookings = bookingDAO.getActiveBookingsByUserId(userId);
            if (!activeBookings.isEmpty()) {
                throw new BusinessException(
                        "You already have a pending or active booking. Please complete or cancel it first.");
            }

            Vehicle v = vehicleDAO.getVehicleById(vehicleId);
            if (!v.isAvailable())
                throw new BusinessException("Vehicle is not available for booking.");

            boolean available = bookingDAO.isVehicleAvailable(vehicleId, start, end);
            if (!available)
                throw new BusinessException("Vehicle is already booked for the selected dates.");

            Booking bk = new Booking(userId, vehicleId, start, end, v.getDailyRate());
            bk.setNotes(notes);

            // If ONLINE payment -> Auto-approve (CONFIRMED)
            if (Constants.PaymentMethod.ONLINE.equals(paymentMethod)) {
                bk.setStatus(Constants.BookingStatus.CONFIRMED);
            }
            bookingDAO.createBooking(bk);

            // Create payment record
            Payment p = new Payment(bk.getBookingId(), bk.getTotalCost(), paymentMethod);
            if (Constants.PaymentMethod.ONLINE.equals(paymentMethod)) {
                p.setPaymentStatus(Constants.PaymentStatus.COMPLETED);
                p.setTransactionId("TXN-" + System.currentTimeMillis());
            } else {
                p.setPaymentStatus(Constants.PaymentStatus.PENDING);
            }
            paymentDAO.createPayment(p);

            return bk;
        } catch (DatabaseException e) {
            throw new BusinessException("Booking failed: " + e.getMessage(), e);
        }
    }

    // ── Confirm booking (Admin) ───────────────────────────────────────────────
    public void confirmBooking(int bookingId) {
        try {
            Booking bk = bookingDAO.getBookingById(bookingId);
            if (!bk.isPending())
                throw new BusinessException("Only PENDING bookings can be confirmed.");
            bk.confirm();
            bookingDAO.updateBooking(bk);
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    // ── Mark pickup (vehicle collected) ─────────────────────────────────────
    public void markPickup(int bookingId) {
        try {
            Booking bk = bookingDAO.getBookingById(bookingId);
            if (!bk.isConfirmed())
                throw new BusinessException("Booking must be CONFIRMED before pickup.");
            bk.activate();
            bk.setPickupDate(LocalDateTime.now());
            vehicleDAO.updateVehicleStatus(bk.getVehicleId(), Constants.VehicleStatus.RENTED);
            bookingDAO.updateBooking(bk);
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    // ── Complete booking (vehicle returned) ──────────────────────────────────
    public Penalty completeBooking(int bookingId) {
        try {
            Booking bk = bookingDAO.getBookingById(bookingId);
            if (!bk.isActive())
                throw new BusinessException("Booking must be ACTIVE to complete.");

            bk.complete();
            bk.setDropoffDate(LocalDateTime.now());
            vehicleDAO.updateVehicleStatus(bk.getVehicleId(), Constants.VehicleStatus.AVAILABLE);

            // Mark payment completed
            Payment p = paymentDAO.getPaymentByBookingId(bookingId);
            if (p != null && p.isPending()) {
                paymentDAO.updatePaymentStatus(p.getPaymentId(), Constants.PaymentStatus.COMPLETED);
            }

            bookingDAO.updateBooking(bk);

            // Check for overdue
            long overdueDays = ChronoUnit.DAYS.between(bk.getEndDate(), LocalDate.now());
            if (overdueDays > 0 && !penaltyDAO.hasPenaltyForBooking(bookingId)) {
                double penaltyAmt = overdueDays * bk.getPenaltyPerDay();
                Penalty penalty = new Penalty(bookingId, bk.getUserId(), (int) overdueDays, penaltyAmt);
                penaltyDAO.createPenalty(penalty);
                return penalty;
            }
            return null;
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    // ── Cancel booking (with refund policy) ─────────────────────────────────
    public double cancelBooking(int bookingId, String reason) {
        try {
            Booking bk = bookingDAO.getBookingById(bookingId);
            if (bk.isCompleted() || bk.isCancelled())
                throw new BusinessException("Cannot cancel a " + bk.getStatus() + " booking.");
            if (bk.isActive())
                throw new BusinessException("Vehicle already picked up. Please return the vehicle instead.");

            // Cancellation refund calculation
            // Cancellation refund calculation
            double refundAmount = 0.0;
            // Only refund if payment was COMPLETED
            Payment p = paymentDAO.getPaymentByBookingId(bookingId);
            boolean wasPaid = p != null && Constants.PaymentStatus.COMPLETED.equals(p.getPaymentStatus());

            if (wasPaid) {
                long hoursUntilStart = ChronoUnit.HOURS.between(LocalDateTime.now(),
                        bk.getStartDate().atStartOfDay());

                if (hoursUntilStart >= Constants.CancellationPolicy.FULL_REFUND_HOURS) {
                    refundAmount = bk.getTotalCost(); // Full refund
                } else if (hoursUntilStart >= Constants.CancellationPolicy.PARTIAL_REFUND_HOURS) {
                    refundAmount = bk.getTotalCost() * Constants.CancellationPolicy.PARTIAL_REFUND_RATE; // 50%
                }
            }
            // < 24h = no refund

            bk.cancel();
            bk.setCancellationReason(reason);
            bookingDAO.updateBooking(bk);

            // Mark payment as refunded if applicable
            if (refundAmount > 0) {
                if (p != null)
                    paymentDAO.updatePaymentStatus(p.getPaymentId(), Constants.PaymentStatus.REFUNDED);
            }

            return refundAmount;
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    // ── Modify booking dates ─────────────────────────────────────────────────
    public Booking modifyBooking(int bookingId, LocalDate newStart, LocalDate newEnd) {
        if (newStart == null || newEnd == null)
            throw new BusinessException("Dates must not be null.");
        if (!newEnd.isAfter(newStart) && !newEnd.equals(newStart))
            throw new BusinessException("End date must be on or after start date.");

        try {
            Booking bk = bookingDAO.getBookingById(bookingId);
            if (!bk.isPending() && !bk.isConfirmed())
                throw new BusinessException("Only PENDING or CONFIRMED bookings can be modified.");

            Vehicle v = vehicleDAO.getVehicleById(bk.getVehicleId());
            bk.setStartDate(newStart);
            bk.setEndDate(newEnd);
            bk.recalculate(v.getDailyRate());
            bookingDAO.updateBooking(bk);

            // Update payment amount
            Payment p = paymentDAO.getPaymentByBookingId(bookingId);
            if (p != null) {
                p.setAmount(bk.getTotalCost());
                paymentDAO.updatePaymentStatus(p.getPaymentId(), Constants.PaymentStatus.PENDING);
            }
            return bk;
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    // ── Queries ───────────────────────────────────────────────────────────────
    public List<Booking> getAllBookings() {
        try {
            return bookingDAO.getAllBookings();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Booking> getMyBookings(int userId) {
        try {
            return bookingDAO.getBookingsByUserId(userId);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Booking> getMyActiveBookings(int userId) {
        try {
            return bookingDAO.getActiveBookingsByUserId(userId);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Booking> getMyPastBookings(int userId) {
        try {
            return bookingDAO.getPastBookingsByUserId(userId);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Booking> getOverdueBookings() {
        try {
            return bookingDAO.getOverdueBookings();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public Booking getBookingById(int id) {
        try {
            return bookingDAO.getBookingById(id);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public boolean isVehicleAvailable(int vehicleId, LocalDate start, LocalDate end) {
        try {
            return bookingDAO.isVehicleAvailable(vehicleId, start, end);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public double calculatePrice(int vehicleId, LocalDate start, LocalDate end) {
        try {
            Vehicle v = vehicleDAO.getVehicleById(vehicleId);
            long days = ChronoUnit.DAYS.between(start, end) + 1;
            return days * v.getDailyRate();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}
