package ca.venn.hometask.service.rule;

import ca.venn.hometask.service.CustomerVelocityContext;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Enforces the $5,000.00 daily accepted load amount cap in UTC.
 */
@Component
public class DailyAmountRule implements VelocityRule {
    private static final BigDecimal MAX_DAILY_AMOUNT = new BigDecimal("5000.00");

    @Override
    public boolean isSatisfied(BigDecimal attemptAmount, CustomerVelocityContext context) {
        return context.dailyAcceptedTotal().add(attemptAmount).compareTo(MAX_DAILY_AMOUNT) <= 0;
    }
}