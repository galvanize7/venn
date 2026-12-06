package ca.venn.hometask.unit.service.rule;

import ca.venn.hometask.service.rule.CustomerVelocityContext;
import ca.venn.hometask.service.rule.VelocityLimits;
import ca.venn.hometask.service.rule.WeeklyAmountRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class WeeklyAmountRuleTest {

    private final WeeklyAmountRule rule = new WeeklyAmountRule();

    @Test
    void allowsLoadWhenWeeklyTotalReachesExactLimit() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                new BigDecimal("2000.00"),
                2,
                new BigDecimal("17500.00")
        );

        assertTrue(rule.isSatisfied(new BigDecimal("2500.00"), context));
    }

    @Test
    void allowsLoadWhenWeeklyAcceptedTotalIsZeroAndAttemptEqualsLimit() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                BigDecimal.ZERO,
                0,
                BigDecimal.ZERO
        );

        assertTrue(rule.isSatisfied(VelocityLimits.MAX_WEEKLY_AMOUNT, context));
    }

    @Test
    void rejectsLoadWhenWeeklyTotalExceedsLimitByOneCent() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                new BigDecimal("3000.00"),
                1,
                VelocityLimits.MAX_WEEKLY_AMOUNT
        );

        assertFalse(rule.isSatisfied(new BigDecimal("0.01"), context));
    }

    @Test
    void rejectsLoadWhenWeeklyTotalAlreadyExceedsLimit() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                new BigDecimal("1000.00"),
                1,
                new BigDecimal("21000.00")
        );

        assertFalse(rule.isSatisfied(new BigDecimal("500.00"), context));
    }
}