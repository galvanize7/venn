package ca.venn.hometask.service.rule;

import java.math.BigDecimal;

public record CustomerVelocityContext(
        BigDecimal dailyAcceptedTotal,
        int dailyAcceptedCount,
        BigDecimal weeklyAcceptedTotal
) {}