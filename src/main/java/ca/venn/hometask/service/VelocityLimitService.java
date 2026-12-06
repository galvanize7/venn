package ca.venn.hometask.service;

import ca.venn.hometask.model.*;
import ca.venn.hometask.repository.FundLoadRepository;
import ca.venn.hometask.service.rule.CustomerVelocityContext;
import ca.venn.hometask.service.rule.VelocityRule;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates idempotency checks, velocity context aggregation, and rule evaluation for fund loads.
 */
@Service
public class VelocityLimitService {

    private static final Logger log = LoggerFactory.getLogger(VelocityLimitService.class);

    private final FundLoadRepository repository;
    private final List<VelocityRule> rules;

    public VelocityLimitService(FundLoadRepository repository, List<VelocityRule> rules) {
        this.repository = repository;
        this.rules = rules;
    }

    /**
     * Evaluates a fund-load attempt against idempotency rules and daily/weekly velocity limits.
     *
     * @param request incoming load attempt payload
     * @return decision response when newly processed, or empty when a duplicate load is ignored
     */
    @Transactional
    public Optional<LoadAttemptResponse> processLoadAttempt(LoadAttemptRequest request) {
        FundLoadId compositeId = new FundLoadId(request.customerId(), request.id());

        if (repository.existsById(compositeId)) {
            log.debug("Ignoring duplicate load id={} for customer={}", request.id(), request.customerId());
            return Optional.empty();
        }

        BigDecimal amount = request.parsedAmount();
        LocalDate loadDate = request.time().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate weekStartDate = loadDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        List<FundsEntity> weeklyLoads = repository
                .findByIdCustomerIdAndWeekStartDateAndAcceptedTrue(request.customerId(), weekStartDate);

        CustomerVelocityContext context = getCustomerVelocityContext(weeklyLoads, loadDate);

        boolean accepted = amount.compareTo(BigDecimal.ZERO) > 0
                && rules.stream().allMatch(rule -> rule.isSatisfied(amount, context));

        repository.save(new FundsEntity(
                compositeId, amount, request.time(), loadDate, weekStartDate, accepted
        ));

        return Optional.of(new LoadAttemptResponse(request.id(), request.customerId(), accepted));
    }

    private static @NonNull CustomerVelocityContext getCustomerVelocityContext(List<FundsEntity> weeklyLoads, LocalDate loadDate) {
        BigDecimal weeklyTotal = BigDecimal.ZERO;
        BigDecimal dailyTotal = BigDecimal.ZERO;
        int dailyCount = 0;

        for (FundsEntity load : weeklyLoads) {
            weeklyTotal = weeklyTotal.add(load.getAmount());
            if (load.getLoadDate().equals(loadDate)) {
                dailyTotal = dailyTotal.add(load.getAmount());
                dailyCount++;
            }
        }

        return new CustomerVelocityContext(dailyTotal, dailyCount, weeklyTotal);
    }
}