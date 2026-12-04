package ca.venn.hometask.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;

public record LoadAttemptRequest(
        @JsonProperty("id") String id,
        @JsonProperty("customer_id") String customerId,
        @JsonProperty("load_amount") String loadAmount,
        @JsonProperty("time") Instant time
) {
    public BigDecimal parsedAmount() {
        if (loadAmount == null || !loadAmount.startsWith("$")) {
            throw new IllegalArgumentException("Invalid load_amount format: " + loadAmount);
        }
        return new BigDecimal(loadAmount.substring(1));
    }
}