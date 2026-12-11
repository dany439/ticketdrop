package io.spring.training.boot.ticket_drop.event.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateEventRequest(
        @NotBlank @Size(max=100) String name,
        @NotNull UUID venueId,
        @NotNull UUID orgId,
        @NotNull OffsetDateTime date) {
}
