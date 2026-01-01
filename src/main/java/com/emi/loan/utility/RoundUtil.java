package com.emi.loan.utility;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RoundUtil {

    public static double roundTo2(double value) {
        return BigDecimal
                .valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
