package ca.venn.hometask.service.rule;

import ca.venn.hometask.service.CustomerVelocityContext;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class WeeklyAmountRule implements VelocityRule {
    private static final BigDecimal MAX_WEEKLY_AMOUNT = new BigDecimal("20000.00");

    @Override
    public boolean isSatisfied(BigDecimal attemptAmount, CustomerVelocityContext context) {
        return context.weeklyAcceptedTotal().add(attemptAmount).compareTo(MAX_WEEKLY_AMOUNT) <= 0;
    }
}