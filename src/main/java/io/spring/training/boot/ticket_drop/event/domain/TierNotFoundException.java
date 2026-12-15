package io.spring.training.boot.ticket_drop.event.domain;

import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;

import java.util.UUID;

public class TierNotFoundException extends NotFoundException {
    public TierNotFoundException(UUID id) {
        super("Tier " + id + " not found");
    }
}