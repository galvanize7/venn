package ca.venn.hometask.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Persistence entity recording a customer fund-load attempt and its acceptance outcome.
 */
@Entity
@Table(name = "funds")
public class FundsEntity {

    @EmbeddedId
    private FundLoadId id;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "load_time", nullable = false)
    private Instant loadTime;

    @Column(name = "load_date", nullable = false)
    private LocalDate loadDate;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(nullable = false)
    private boolean accepted;

    protected FundsEntity() {}

    public FundsEntity(FundLoadId id, BigDecimal amount, Instant loadTime,
                       LocalDate loadDate, LocalDate weekStartDate, boolean accepted) {
        this.id = id;
        this.amount = amount;
        this.loadTime = loadTime;
        this.loadDate = loadDate;
        this.weekStartDate = weekStartDate;
        this.accepted = accepted;
    }

    public BigDecimal getAmount() { return amount; }
    public LocalDate getLoadDate() { return loadDate; }
    public boolean isAccepted() { return accepted; }
}