package ca.venn.hometask.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoadAttemptResponse(
        @JsonProperty("id") String id,
        @JsonProperty("customer_id") String customerId,
        @JsonProperty("accepted") boolean accepted
) {}