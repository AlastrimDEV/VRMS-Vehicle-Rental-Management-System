// PaymentService.java
package com.rental.service;

import com.rental.dao.PaymentDAO;
import com.rental.exception.BusinessException;
import com.rental.exception.DatabaseException;
import com.rental.model.Payment;

import java.util.List;
import java.util.Map;

public class PaymentService {
    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
    }

    public Payment getPaymentByBookingId(int bookingId) {
        try {
            return paymentDAO.getPaymentByBookingId(bookingId);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Payment> getAllPayments() {
        try {
            return paymentDAO.getAllPayments();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public double getTotalRevenue() {
        try {
            return paymentDAO.getTotalRevenue();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public double getDailyRevenue() {
        try {
            return paymentDAO.getDailyRevenue();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public double getMonthlyRevenue() {
        try {
            return paymentDAO.getMonthlyRevenue();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public double getYearlyRevenue() {
        try {
            return paymentDAO.getYearlyRevenue();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public Map<String, Double> getMonthlyRevenueChart() {
        try {
            return paymentDAO.getMonthlyRevenueChart();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}
