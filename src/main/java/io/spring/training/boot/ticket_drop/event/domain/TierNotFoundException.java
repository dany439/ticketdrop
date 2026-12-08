package io.spring.training.boot.ticket_drop.event.domain;

import java.util.UUID;

public class TierNotFoundException extends RuntimeException {
    public TierNotFoundException(UUID id) {
        super("Tier " + id + " not found");
    }
}