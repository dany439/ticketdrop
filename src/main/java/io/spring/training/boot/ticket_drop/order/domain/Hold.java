package io.spring.training.boot.ticket_drop.order.domain;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "holds")
public class Hold {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "no_of_tickets")
    private int quantity;

    @Column(name = "expiry_date")
    private OffsetDateTime expiresAt;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private HoldStatus holdStatus;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "ticket_tier_id")
    private UUID tierId;

    @Column(name = "user_id")
    private UUID userId;

    public void convert(OffsetDateTime now){
        if (holdStatus != HoldStatus.ACTIVE)
            throw new OrderRuleViolationException("Hold status should be ACTIVE");
        if (!now.isBefore(expiresAt))
            throw new OrderRuleViolationException("Hold expired");
        holdStatus = HoldStatus.CONVERTED;
    }

    protected Hold() {
    }

    public UUID getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public OffsetDateTime getExpiresAt() {
        return expiresAt;
    }

    public HoldStatus getHoldStatus() {
        return holdStatus;
    }

    public UUID getEventId() {
        return eventId;
    }

    public UUID getTierId() {
        return tierId;
    }

    public UUID getUserId() {
        return userId;
    }
}
