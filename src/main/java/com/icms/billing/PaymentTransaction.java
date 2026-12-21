
package com.icms.billing;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentTransaction {

    private final int paymentId;
    private final int sessionId;
    private final String customerName;
    private final BigDecimal amountPaid;
    private final String paymentMethod;
    private final LocalDateTime paymentDate;
    private final String receivedBy;

    public PaymentTransaction(
            int paymentId,
            int sessionId,
            String customerName,
            BigDecimal amountPaid,
            String paymentMethod,
            LocalDateTime paymentDate,
            String receivedBy) {

        this.paymentId = paymentId;
        this.sessionId = sessionId;
        this.customerName = customerName;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
        this.receivedBy = receivedBy;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getReceivedBy() {
        return receivedBy;
    }
}
