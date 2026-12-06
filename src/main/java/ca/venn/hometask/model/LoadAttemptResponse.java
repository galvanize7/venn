package ca.venn.hometask.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Output payload reporting whether a non-duplicate load attempt was accepted.
 */
public record LoadAttemptResponse(
        @JsonProperty("id") String id,
        @JsonProperty("customer_id") String customerId,
        @JsonProperty("accepted") boolean accepted
) {}