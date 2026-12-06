package ca.venn.hometask.service.rule;

import ca.venn.hometask.service.CustomerVelocityContext;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Enforces the maximum of three accepted fund loads per customer per UTC day.
 */
@Component
public class DailyCountRule implements VelocityRule {
    @Override
    public boolean isSatisfied(BigDecimal attemptAmount, CustomerVelocityContext context) {
        return context.dailyAcceptedCount() + 1 <= VelocityLimits.MAX_DAILY_LOADS;
    }
}