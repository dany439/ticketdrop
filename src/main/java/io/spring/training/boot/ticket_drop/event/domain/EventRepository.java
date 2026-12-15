package io.spring.training.boot.ticket_drop.event.domain;

import java.util.Optional;
import java.util.UUID;

public interface EventRepository {
    Optional<Event> findById(UUID id);
    Event save(Event event);
}
