package ca.venn.hometask.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Immutable input payload representing a single JSON fund-load attempt.
 */
public record LoadAttemptRequest(
        @JsonProperty("id") String id,
        @JsonProperty("customer_id") String customerId,
        @JsonProperty("load_amount") String loadAmount,
        @JsonProperty("time") Instant time
) {
    /**
     * Parses the dollar-prefixed {@code load_amount} string into a {@link BigDecimal}.
     *
     * @return parsed monetary amount
     * @throws IllegalArgumentException if {@code loadAmount} is null or does not start with {@code "$"}
     */
    public BigDecimal parsedAmount() {
        if (loadAmount == null || !loadAmount.startsWith("$")) {
            throw new IllegalArgumentException("Invalid load_amount format: " + loadAmount);
        }
        return new BigDecimal(loadAmount.substring(1));
    }
}