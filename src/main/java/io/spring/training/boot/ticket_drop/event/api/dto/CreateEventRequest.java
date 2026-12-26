package io.spring.training.boot.ticket_drop.event.api.dto;

import io.spring.training.boot.ticket_drop.event.application.command.CreateEventCommand;
import io.spring.training.boot.ticket_drop.event.domain.EventCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateEventRequest(
        @NotBlank @Size(max=100) String name,
        @NotNull UUID venueId,
        @NotNull UUID orgId,
        @NotNull OffsetDateTime date,
        EventCategory category) {

    public CreateEventCommand toCommand() {
        return new CreateEventCommand(name, venueId, orgId, date, category);
    }
}
