package io.spring.training.boot.ticket_drop.event.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Event {
    private final UUID id;
    private String name;
    private String venue;
    private String city;
    private LocalDateTime date;
    private EventStatus status;
    private List<TicketTier> tiers;

    public Event(String name, String venue, String city, LocalDateTime date) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.venue = venue;
        this.city = city;
        this.date = date;
        status = EventStatus.DRAFT;
        tiers = new ArrayList<>();
    }

    public String getName() {
        return name;
    }


    public String getVenue() {
        return venue;
    }

    public String getCity() {
        return city;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public UUID getId() {
        return id;
    }

    public EventStatus getStatus() {
        return status;
    }

    public List<TicketTier> getTiers() {
        return List.copyOf(tiers);
    }

    public void publish(LocalDateTime now){
        if (status != EventStatus.DRAFT)
            throw new EventRuleViolationException("Only a DRAFT can be published, this one is " + status);

        if(!this.date.isAfter(now))
            throw new EventRuleViolationException("Cannot publish an event that has already happened");

        if (tiers.isEmpty())
            throw new EventRuleViolationException("Cannot publish an event with no tiers");

        this.status = EventStatus.PUBLISHED;
    }

    public void cancel(){
        if (status == EventStatus.CANCELLED)
            throw new EventRuleViolationException("Cannot cancel a canceled event");
        this.status = EventStatus.CANCELLED;
    }

    public void addTier(TicketTier tier){
        if (status != EventStatus.DRAFT)
            throw new EventRuleViolationException("Tiers can only be modified when the status is DRAFT");


        boolean exists= tiers.stream().anyMatch(item -> item.getName().equalsIgnoreCase(tier.getName()));

        if (exists)
            throw new EventRuleViolationException("Tier '" + tier.getName() + "' already exists");
        tiers.add(tier);
    }

    public void removeTier(UUID tierID){
        if (status != EventStatus.DRAFT)
            throw new EventRuleViolationException("Tiers can only be modified when the status is DRAFT");

        boolean removed = tiers.removeIf(i -> i.getId().equals(tierID));

        if (!removed) {
            throw new TierNotFoundException(tierID);
        }
    }


}
