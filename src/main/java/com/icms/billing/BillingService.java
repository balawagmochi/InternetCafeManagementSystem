package com.icms.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BillingService {

    private static final BigDecimal HOURLY_RATE =
            new BigDecimal("15.00");

    public BigDecimal calculateCharge(int durationMinutes) {

        BigDecimal hours = BigDecimal.valueOf(durationMinutes)
                .divide(BigDecimal.valueOf(60), 4,
                        RoundingMode.HALF_UP);

        return hours.multiply(HOURLY_RATE)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
