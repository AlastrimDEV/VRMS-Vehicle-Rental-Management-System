// Payment.java
package com.rental.model;

import com.rental.util.Constants;

import java.time.LocalDateTime;

public class Payment {
    private int paymentId;
    private int bookingId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private LocalDateTime paymentDate;

    public Payment() {
    }

    public Payment(int bookingId, double amount, String paymentMethod) {
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = Constants.PaymentStatus.PENDING;
        this.paymentDate = LocalDateTime.now();
    }

    public Payment(int paymentId, int bookingId, double amount, String paymentMethod, String paymentStatus, String transactionId, LocalDateTime paymentDate) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.paymentDate = paymentDate;
    }

    public void processPayment() {
        this.paymentStatus = Constants.PaymentStatus.COMPLETED;
        this.transactionId = generateTransactionId();
        this.paymentDate = LocalDateTime.now();
    }

    public void failPayment() {
        this.paymentStatus = Constants.PaymentStatus.FAILED;
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis();
    }

    public boolean isCompleted() {
        return Constants.PaymentStatus.COMPLETED.equalsIgnoreCase(this.paymentStatus);
    }

    public boolean isPending() {
        return Constants.PaymentStatus.PENDING.equalsIgnoreCase(this.paymentStatus);
    }

    public boolean isFailed() {
        return Constants.PaymentStatus.FAILED.equalsIgnoreCase(this.paymentStatus);
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", bookingId=" + bookingId +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", transactionId='" + transactionId + '\'' +
                '}';
    }
}
