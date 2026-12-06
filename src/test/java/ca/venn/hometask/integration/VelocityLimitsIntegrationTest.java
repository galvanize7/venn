package ca.venn.hometask.integration;

import ca.venn.hometask.model.FundLoadId;
import ca.venn.hometask.model.FundsEntity;
import ca.venn.hometask.model.LoadAttemptRequest;
import ca.venn.hometask.model.LoadAttemptResponse;
import ca.venn.hometask.repository.FundLoadRepository;
import ca.venn.hometask.service.VelocityLimitService;
import ca.venn.hometask.service.rule.VelocityLimits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "app.runner.enabled=false")
class VelocityLimitsIntegrationTest {

    @Autowired
    private VelocityLimitService velocityLimitService;

    @Autowired
    private FundLoadRepository fundLoadRepository;

    @BeforeEach
    void cleanDatabase() {
        fundLoadRepository.deleteAll();
    }

    @Test
    void acceptsValidLoadAndPersistsEntity() {
        LoadAttemptRequest request = new LoadAttemptRequest(
                "1",
                "cust-1",
                "$1500.00",
                Instant.parse("2026-12-07T10:15:30Z")
        );

        Optional<LoadAttemptResponse> response = velocityLimitService.processLoadAttempt(request);

        assertTrue(response.isPresent());
        assertEquals(new LoadAttemptResponse("1", "cust-1", true), response.get());
        assertEquals(1L, fundLoadRepository.count());

        FundsEntity saved = fundLoadRepository.findById(new FundLoadId("cust-1", "1")).orElseThrow();
        assertTrue(saved.isAccepted());
        assertEquals(new BigDecimal("1500.0000"), saved.getAmount());
        assertEquals(LocalDate.of(2026, 12, 7), saved.getLoadDate());
    }

    @Test
    void ignoresDuplicateLoadIdForSameCustomer() {
        LoadAttemptRequest first = new LoadAttemptRequest(
                "1",
                "cust-1",
                "$2000.00",
                Instant.parse("2026-12-07T10:00:00Z")
        );
        LoadAttemptRequest duplicate = new LoadAttemptRequest(
                "1",
                "cust-1",
                "$2000.00",
                Instant.parse("2026-12-07T11:00:00Z")
        );

        assertTrue(velocityLimitService.processLoadAttempt(first).orElseThrow().accepted());
        assertTrue(velocityLimitService.processLoadAttempt(duplicate).isEmpty());
        assertEquals(1L, fundLoadRepository.count());
    }

    @Test
    void allowsSameLoadIdForDifferentCustomers() {
        LoadAttemptRequest cust1 = new LoadAttemptRequest(
                "shared-id",
                "cust-1",
                "$1000.00",
                Instant.parse("2026-12-07T10:00:00Z")
        );
        LoadAttemptRequest cust2 = new LoadAttemptRequest(
                "shared-id",
                "cust-2",
                "$1000.00",
                Instant.parse("2026-12-07T10:05:00Z")
        );

        assertTrue(velocityLimitService.processLoadAttempt(cust1).orElseThrow().accepted());
        assertTrue(velocityLimitService.processLoadAttempt(cust2).orElseThrow().accepted());
        assertEquals(2L, fundLoadRepository.count());
    }

    @Test
    void declinesLoadExceedingDailyAmountLimit() {
        assertTrue(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("1", "cust-1", "$5000.00", Instant.parse("2026-12-07T09:00:00Z"))
        ).orElseThrow().accepted());

        Optional<LoadAttemptResponse> declined = velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("2", "cust-1", "$0.01", Instant.parse("2026-12-07T09:05:00Z"))
        );

        assertTrue(declined.isPresent());
        assertFalse(declined.get().accepted());
    }

    @Test
    void declinesFourthLoadOnSameUtcDayEvenWithSmallAmount() {
        Instant base = Instant.parse("2026-12-07T12:00:00Z");

        for (int i = 1; i <= VelocityLimits.MAX_DAILY_LOADS; i++) {
            assertTrue(velocityLimitService.processLoadAttempt(
                    new LoadAttemptRequest(String.valueOf(i), "cust-1", "$10.00", base.plusSeconds(i))
            ).orElseThrow().accepted());
        }

        Optional<LoadAttemptResponse> fourth = velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("4", "cust-1", "$10.00", base.plusSeconds(10))
        );

        assertTrue(fourth.isPresent());
        assertFalse(fourth.get().accepted());
    }

    @Test
    void declinedLoadDoesNotCountTowardDailyOrWeeklyLimits() {
        // Exceeds daily limit and gets declined
        assertFalse(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("1", "cust-1", "$6000.00", Instant.parse("2026-12-07T09:00:00Z"))
        ).orElseThrow().accepted());

        // Subsequent $5000.00 load on the same day should still be accepted
        Optional<LoadAttemptResponse> next = velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("2", "cust-1", "$5000.00", Instant.parse("2026-12-07T09:10:00Z"))
        );

        assertTrue(next.isPresent());
        assertTrue(next.get().accepted());
    }

    @Test
    void enforcesWeeklyAmountLimitAcrossMondayToSundayUtcWeek() {
        // 2026-12-07 is Monday (ISO week start in UTC)
        assertTrue(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("1", "cust-1", "$5000.00", Instant.parse("2026-12-07T10:00:00Z"))
        ).orElseThrow().accepted());
        assertTrue(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("2", "cust-1", "$5000.00", Instant.parse("2026-12-08T10:00:00Z"))
        ).orElseThrow().accepted());
        assertTrue(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("3", "cust-1", "$5000.00", Instant.parse("2026-12-09T10:00:00Z"))
        ).orElseThrow().accepted());
        assertTrue(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("4", "cust-1", "$5000.00", Instant.parse("2026-12-10T10:00:00Z"))
        ).orElseThrow().accepted());

        // Weekly total is now $20,000.00; Friday load fails weekly cap
        assertFalse(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("5", "cust-1", "$1.00", Instant.parse("2026-12-11T10:00:00Z"))
        ).orElseThrow().accepted());

        // Next Monday (2026-12-14) starts a new week
        assertTrue(velocityLimitService.processLoadAttempt(
                new LoadAttemptRequest("6", "cust-1", "$5000.00", Instant.parse("2026-12-14T10:00:00Z"))
        ).orElseThrow().accepted());
    }
}