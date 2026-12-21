
package com.icms.reports;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyReport {

    private final LocalDate reportDate;
    private final int transactionCount;
    private final BigDecimal totalSales;
    private final BigDecimal cashTotal;
    private final BigDecimal gcashTotal;
    private final BigDecimal otherTotal;

    public DailyReport(
            LocalDate reportDate,
            int transactionCount,
            BigDecimal totalSales,
            BigDecimal cashTotal,
            BigDecimal gcashTotal,
            BigDecimal otherTotal) {

        this.reportDate = reportDate;
        this.transactionCount = transactionCount;
        this.totalSales = totalSales;
        this.cashTotal = cashTotal;
        this.gcashTotal = gcashTotal;
        this.otherTotal = otherTotal;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public BigDecimal getCashTotal() {
        return cashTotal;
    }

    public BigDecimal getGcashTotal() {
        return gcashTotal;
    }

    public BigDecimal getOtherTotal() {
        return otherTotal;
    }
}
