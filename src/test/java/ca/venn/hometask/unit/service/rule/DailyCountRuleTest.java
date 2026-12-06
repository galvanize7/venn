package ca.venn.hometask.unit.service.rule;

import ca.venn.hometask.service.rule.CustomerVelocityContext;
import ca.venn.hometask.service.rule.DailyCountRule;
import ca.venn.hometask.service.rule.VelocityLimits;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DailyCountRuleTest {

    private final DailyCountRule rule = new DailyCountRule();

    @Test
    void allowsFirstLoadOfDay() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                BigDecimal.ZERO,
                0,
                BigDecimal.ZERO
        );

        assertTrue(rule.isSatisfied(new BigDecimal("500.00"), context));
    }

    @Test
    void allowsThirdLoadOfDayWhenTwoAlreadyAccepted() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                new BigDecimal("2000.00"),
                VelocityLimits.MAX_DAILY_LOADS - 1,
                new BigDecimal("2000.00")
        );

        assertTrue(rule.isSatisfied(new BigDecimal("500.00"), context));
    }

    @Test
    void rejectsFourthLoadOfDayWhenThreeAlreadyAccepted() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                new BigDecimal("3000.00"),
                VelocityLimits.MAX_DAILY_LOADS,
                new BigDecimal("3000.00")
        );

        assertFalse(rule.isSatisfied(new BigDecimal("100.00"), context));
    }
}