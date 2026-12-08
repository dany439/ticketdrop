package io.spring.training.boot.ticket_drop.event.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class TicketTier {
    private final UUID id;
    private String name;
    private BigDecimal price;
    private int capacity;
    private  int sold;

    public TicketTier(String name, BigDecimal price, int capacity) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.sold = 0;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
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
}
