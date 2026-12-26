package io.spring.training.boot.ticket_drop.event.application.command;

import io.spring.training.boot.ticket_drop.event.domain.EventCategory;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Input of CreateEventUseCase. Already validated by the API layer; no HTTP or validation annotations here. */
public record CreateEventCommand(String name, UUID venueId, UUID orgId, OffsetDateTime date, EventCategory category) {
}
