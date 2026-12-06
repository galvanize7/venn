package ca.venn.hometask.service.rule;

import ca.venn.hometask.service.CustomerVelocityContext;

import java.math.BigDecimal;

public interface VelocityRule {
    /**
     * Checks whether the load attempt satisfies this velocity limit rule.
     *
     * @param attemptAmount monetary amount of the current load attempt
     * @param context aggregated accepted load totals and count for the customer
     * @return {@code true} if the rule passes, {@code false} otherwise
     */
    boolean isSatisfied(BigDecimal attemptAmount, CustomerVelocityContext context);
}