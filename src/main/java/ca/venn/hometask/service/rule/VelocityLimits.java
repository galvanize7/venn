package ca.venn.hometask.service.rule;

import java.math.BigDecimal;

/**
 * Shared velocity limit thresholds for fund-load evaluation and integration tests.
 */
public final class VelocityLimits {

    /**
     * Maximum daily load amount for each customer.
     */
    public static final BigDecimal MAX_DAILY_AMOUNT = new BigDecimal("5000.00");

    /**
     * Maximum weekly load amount for each customer.
     */
    public static final BigDecimal MAX_WEEKLY_AMOUNT = new BigDecimal("20000.00");

    /**
     * Maximum daily load count for each customer.
     */
    public static final int MAX_DAILY_LOADS = 3;

    private VelocityLimits() {}
}