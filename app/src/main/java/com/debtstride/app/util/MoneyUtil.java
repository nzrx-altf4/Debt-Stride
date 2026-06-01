package com.debtstride.app.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtil {

    private MoneyUtil() { }

    public static long toMinor(String majorAmount) {
        if (majorAmount == null) return 0L;
        String cleaned = majorAmount.replace(",", "").trim();
        if (cleaned.isEmpty()) return 0L;
        return new BigDecimal(cleaned)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    public static String fromMinor(long minor) {
        return BigDecimal.valueOf(minor)
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    public static int percentToBps(String percent) {
        if (percent == null) return 0;
        String cleaned = percent.replace(",", "").trim();
        if (cleaned.isEmpty()) return 0;
        return new BigDecimal(cleaned)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .intValueExact();
    }

    public static String bpsToPercent(int bps) {
        return BigDecimal.valueOf(bps)
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }
}
