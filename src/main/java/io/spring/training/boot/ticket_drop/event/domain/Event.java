package io.spring.training.boot.ticket_drop.event.domain;

import io.spring.training.boot.ticket_drop.organization.domain.Organization;
import io.spring.training.boot.ticket_drop.venue.domain.Venue;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static jakarta.persistence.CascadeType.ALL;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title")
    private String name;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @Column(name = "category")
    @Enumerated(EnumType.STRING)
    private EventCategory category;

    @Column(name = "start_date_time")
    private OffsetDateTime date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id")
    private Venue venue;

    @OneToMany(mappedBy = "event", cascade = ALL, orphanRemoval = true)
    private List<TicketTier> tiers = new ArrayList<>();

    protected Event() {
    }

    public Event(String name, OffsetDateTime date, Organization organization, Venue venue, EventCategory category) {
        this.name = name;
        this.date = date;
        this.organization = organization;
        this.venue = venue;
        this.status = EventStatus.DRAFT;
        this.category = category != null ? category : EventCategory.OTHER;
    }

    public String getName() {
        return name;
    }

    public Organization getOrganization() {
        return organization;
    }

    public Venue getVenue() {
        return venue;
    }

    public OffsetDateTime getDate() {
        return date;
    }

    public UUID getId() {
        return id;
    }

    public EventStatus getStatus() {
        return status;
    }

    public EventCategory getCategory() {
        return category;
    }

    public List<TicketTier> getTiers() {
        return List.copyOf(tiers);
    }

    public void publish(OffsetDateTime now) {
        if (status != EventStatus.DRAFT)
            throw new EventRuleViolationException("Only a DRAFT can be published, this one is " + status);

        if (!this.date.isAfter(now))
            throw new EventRuleViolationException("Cannot publish an event that has already happened");

        if (tiers.isEmpty())
            throw new EventRuleViolationException("Cannot publish an event with no tiers");

        this.status = EventStatus.PUBLISHED;
    }

    public void cancel() {
        if (status == EventStatus.CANCELLED)
            throw new EventRuleViolationException("Cannot cancel a canceled event");
        this.status = EventStatus.CANCELLED;
    }

    public void addTier(TicketTier tier) {
        if (status != EventStatus.DRAFT)
            throw new EventRuleViolationException("Tiers can only be modified when the status is DRAFT");


        boolean exists = tiers.stream().anyMatch(item -> item.getName().equalsIgnoreCase(tier.getName()));

        if (exists)
            throw new EventRuleViolationException("Tier '" + tier.getName() + "' already exists");

        if (!tiers.isEmpty() && !tiers.getFirst().getPrice().currency().equals(tier.getPrice().currency()))
            throw new EventRuleViolationException("Added tier currency does not match existing tiers currency");

        tiers.add(tier);
        tier.setEvent(this);
    }

    public void removeTier(UUID tierID) {
        if (status != EventStatus.DRAFT)
            throw new EventRuleViolationException("Tiers can only be modified when the status is DRAFT");

        boolean removed = tiers.removeIf(i -> i.getId().equals(tierID));

        if (!removed) {
            throw new TierNotFoundException(tierID);
        }
    }

    public void reserve(UUID tierId, int n, OffsetDateTime now) {
        if (this.status != EventStatus.PUBLISHED)
            throw new EventRuleViolationException("Cannot reserve seats in a non-published event");

        if (!now.isBefore(date))
            throw new EventRuleViolationException("Cannot reserve a past event");

        tier(tierId).reserve(n);
    }

    public TicketTier tier(UUID tierId) {
        boolean found = false;
        TicketTier result = null;
        for (TicketTier tier : tiers) {
            if (tier.getId().equals(tierId)) {
                result = tier;
                found = true;
            }
        }

        if (!found)
            throw new TierNotFoundException(tierId);

        return result;
    }

    public void release(UUID tierId, int n) {
        tier(tierId).release(n);
    }

}
