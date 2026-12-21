
package com.icms.sessions;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Session {

    private int sessionId;
    private int customerId;
    private int computerId;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private int durationMinutes;

    private BigDecimal hourlyRate;
    private BigDecimal amountDue;

    private String status;

    // Optional display information from related tables
    private String customerName;
    private String computerName;

    // Constructor for creating a new session
    public Session(int customerId, int computerId,
                    LocalDateTime startTime,
                    BigDecimal hourlyRate) {

        this.customerId = customerId;
        this.computerId = computerId;
        this.startTime = startTime;

        this.hourlyRate = hourlyRate;
        this.amountDue = BigDecimal.ZERO;

        this.durationMinutes = 0;
        this.status = "ACTIVE";
        this.endTime = null;
    }

    // Constructor for retrieving existing sessions
    public Session(int sessionId, int customerId, int computerId,
                   LocalDateTime startTime, LocalDateTime endTime,
                   int durationMinutes, BigDecimal hourlyRate,
                   BigDecimal amountDue, String status) {

        this.sessionId = sessionId;
        this.customerId = customerId;
        this.computerId = computerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
        this.hourlyRate = hourlyRate;
        this.amountDue = amountDue;
        this.status = status;
    }

    // Getters
    public int getSessionId() {
        return sessionId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getComputerId() {
        return computerId;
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

    public String getStatus() {
        return status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getComputerName() {
        return computerName;
    }

    // Setters
    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setComputerId(int computerId) {
        this.computerId = computerId;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public void setAmountDue(BigDecimal amountDue) {
        this.amountDue = amountDue;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setComputerName(String computerName) {
        this.computerName = computerName;
    }
}
