package ca.venn.hometask.unit.service.rule;

import ca.venn.hometask.service.rule.CustomerVelocityContext;
import ca.venn.hometask.service.rule.DailyAmountRule;
import ca.venn.hometask.service.rule.VelocityLimits;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DailyAmountRuleTest {

    private final DailyAmountRule rule = new DailyAmountRule();

    @Test
    void allowsExactDailyLimitBoundary() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                new BigDecimal("4000.00"), 1, new BigDecimal("4000.00")
        );

        assertTrue(rule.isSatisfied(new BigDecimal("1000.00"), context));
    }

    @Test
    void rejectsWhenExceedingDailyLimit() {
        CustomerVelocityContext context = new CustomerVelocityContext(
                VelocityLimits.MAX_DAILY_AMOUNT, 1, VelocityLimits.MAX_DAILY_AMOUNT
        );

        assertFalse(rule.isSatisfied(new BigDecimal("0.01"), context));
    }
}