// Invoice.java
package com.rental.model;

import java.time.LocalDateTime;

public class Invoice {
    private int invoiceId;
    private int bookingId;
    private double totalAmount;
    private String paymentMethod;
    private String status;
    private String invoiceNumber;
    private LocalDateTime issuedDate;

    public Invoice() {
    }

    public Invoice(int bookingId, double totalAmount, String paymentMethod) {
        this.bookingId = bookingId;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.status = "PENDING";
        this.invoiceNumber = generateInvoiceNumber();
        this.issuedDate = LocalDateTime.now();
    }

    public Invoice(int invoiceId, int bookingId, double totalAmount, String paymentMethod, String status, String invoiceNumber, LocalDateTime issuedDate) {
        this.invoiceId = invoiceId;
        this.bookingId = bookingId;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.invoiceNumber = invoiceNumber;
        this.issuedDate = issuedDate;
    }

    public void markAsPaid() {
        this.status = "PAID";
    }

    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }

    public boolean isPaid() {
        return "PAID".equalsIgnoreCase(this.status);
    }

    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(this.status);
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public LocalDateTime getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDateTime issuedDate) {
        this.issuedDate = issuedDate;
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "invoiceId=" + invoiceId +
                ", bookingId=" + bookingId +
                ", totalAmount=" + totalAmount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", status='" + status + '\'' +
                ", invoiceNumber='" + invoiceNumber + '\'' +
                '}';
    }
}
