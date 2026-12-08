package io.spring.training.boot.ticket_drop.event.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateEventRequest(
        @NotBlank @Size(max=100) String name,
        @NotBlank @Size(max=100)String venue,
        @NotBlank @Size(max=100)String city,
        @NotNull LocalDateTime date) {
}
