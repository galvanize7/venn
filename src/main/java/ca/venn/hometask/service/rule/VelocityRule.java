package ca.venn.hometask.service.rule;

import ca.venn.hometask.service.CustomerVelocityContext;

import java.math.BigDecimal;

public interface VelocityRule {
    boolean isSatisfied(BigDecimal attemptAmount, CustomerVelocityContext context);
}