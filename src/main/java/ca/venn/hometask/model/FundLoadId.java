package ca.venn.hometask.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

/**
 * Composite primary key identifying a load attempt uniquely per customer and load ID.
 */
@Embeddable
public record FundLoadId(
        @Column(name = "customer_id", nullable = false) String customerId,
        @Column(name = "load_id", nullable = false) String loadId
) implements Serializable {}