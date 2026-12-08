package io.spring.training.boot.ticket_drop.event.domain;

import java.util.UUID;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(UUID id) {
        super("Event " + id + " not found");
    }
}