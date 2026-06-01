package com.debtstride.app.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class InterestCalculator {

    private InterestCalculator() { }

    public static final int BPS_DENOMINATOR = 10_000;
    public static final int DAYS_PER_YEAR = 365;
    public static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;

    public static final class Accrual {
        public final long interestMinor;
        public final long penaltyMinor;
        public final long outstandingMinor;

        public Accrual(long interestMinor, long penaltyMinor, long outstandingMinor) {
            this.interestMinor = interestMinor;
            this.penaltyMinor = penaltyMinor;
            this.outstandingMinor = outstandingMinor;
        }
    }

    public static Accrual compute(long principalMinor,
                                  int annualInterestRateBps,
                                  int penaltyRateBps,
                                  long activatedAtMillis,
                                  long dueDateMillis,
                                  long asOfMillis,
                                  long amountPaidMinor,
                                  boolean settled) {
        if (settled) {
            return new Accrual(0L, 0L, principalMinor - amountPaidMinor);
        }
        long daysElapsed = daysBetween(activatedAtMillis, asOfMillis);
        long daysOverdue = daysBetween(dueDateMillis, asOfMillis);

        long interestMinor = accrue(principalMinor, annualInterestRateBps, daysElapsed);
        long penaltyMinor = accrue(principalMinor, penaltyRateBps, daysOverdue);
        long outstanding = principalMinor + interestMinor + penaltyMinor - amountPaidMinor;
        return new Accrual(interestMinor, penaltyMinor, outstanding);
    }

    static long accrue(long principalMinor, int rateBps, long days) {
        if (principalMinor <= 0L || rateBps <= 0 || days <= 0L) {
            return 0L;
        }
        return BigDecimal.valueOf(principalMinor)
                .multiply(BigDecimal.valueOf(rateBps))
                .multiply(BigDecimal.valueOf(days))
                .divide(BigDecimal.valueOf((long) BPS_DENOMINATOR * DAYS_PER_YEAR), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    static long daysBetween(long startMillis, long endMillis) {
        if (endMillis <= startMillis) {
            return 0L;
        }
        return (endMillis - startMillis) / MILLIS_PER_DAY;
    }
}
