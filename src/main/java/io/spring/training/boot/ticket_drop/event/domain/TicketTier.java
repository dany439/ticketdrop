package io.spring.training.boot.ticket_drop.event.domain;

import io.spring.training.boot.ticket_drop.shared.domain.Money;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "ticket_tiers")
public class TicketTier {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name")
    private String name;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "price"))
    @AttributeOverride(name = "currency", column = @Column(name = "currency"))
    private Money price;

    @Column(name = "capacity")
    private int capacity;

    @Column(name = "sold")
    private  int sold;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    protected TicketTier() {
    }

    public TicketTier(String name, Money price, int capacity) {
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.sold = 0;
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public UUID getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSold() {
        return sold;
    }

    public Event getEvent() {
        return event;
    }

    void setEvent(Event event) {
        this.event = event;
    }

    void reserve(int n){
        if (n <= 0)
            throw new IllegalArgumentException("Must reserve at least 1 seat");

        if (capacity - sold < n)
            throw new EventRuleViolationException("Cannot reserve more than the available amount of seats");

        sold += n;
    }

    void release(int n) {
        if (n <= 0)
            throw new IllegalArgumentException("must release at least 1 seat");

        if (n > sold)
            throw new IllegalArgumentException("Cannot release more than the amount sold");

        sold -= n;
    }
}
