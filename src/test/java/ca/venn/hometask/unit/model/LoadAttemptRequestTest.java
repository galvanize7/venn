package ca.venn.hometask.unit.model;

import ca.venn.hometask.model.LoadAttemptRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class LoadAttemptRequestTest {

    @Test
    void parsesDollarPrefixedAmount() {
        LoadAttemptRequest req = new LoadAttemptRequest(
                "10", "cust-1", "$123.45", Instant.parse("2026-12-06T12:00:00Z")
        );

        assertEquals(new BigDecimal("123.45"), req.parsedAmount());
    }

    @Test
    void throwsOnMissingDollarSign() {
        LoadAttemptRequest req = new LoadAttemptRequest(
                "10", "cust-1", "123.45", Instant.parse("2026-12-06T12:00:00Z")
        );

        assertThrows(IllegalArgumentException.class, req::parsedAmount);
    }
}