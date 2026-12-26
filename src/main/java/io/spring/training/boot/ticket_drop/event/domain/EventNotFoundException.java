package io.spring.training.boot.ticket_drop.event.domain;

import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;

import java.util.UUID;

public class EventNotFoundException extends NotFoundException {
    public EventNotFoundException(UUID id) {
        super("Event " + id + " not found");
    }
}