package ca.venn.hometask.service;

import java.math.BigDecimal;

public record CustomerVelocityContext(
        BigDecimal dailyAcceptedTotal,
        int dailyAcceptedCount,
        BigDecimal weeklyAcceptedTotal
) {}