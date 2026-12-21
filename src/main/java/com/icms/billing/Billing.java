
package com.icms.billing;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Billing {

    private final int sessionId;
    private final String customerName;
    private final String computerName;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final int durationMinutes;
    private final BigDecimal hourlyRate;
    private final BigDecimal amountDue;
    private final BigDecimal amountPaid;
    private final BigDecimal balance;
    private final String paymentStatus;

    public Billing(
            int sessionId,
            String customerName,
            String computerName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            int durationMinutes,
            BigDecimal hourlyRate,
            BigDecimal amountDue,
            BigDecimal amountPaid,
            BigDecimal balance,
            String paymentStatus) {

        this.sessionId = sessionId;
        this.customerName = customerName;
        this.computerName = computerName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
        this.hourlyRate = hourlyRate;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.balance = balance;
        this.paymentStatus = paymentStatus;
    }

    public int getSessionId() {
        return sessionId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getComputerName() {
        return computerName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public BigDecimal getAmountDue() {
        return amountDue;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}
