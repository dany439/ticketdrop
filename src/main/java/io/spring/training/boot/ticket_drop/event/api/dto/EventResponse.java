package io.spring.training.boot.ticket_drop.event.api.dto;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record EventResponse(UUID id, String name, String venue, String city, LocalDateTime date,
                            EventStatus status, List<TierResponse> tiers) {

    public static EventResponse from(Event event) {
        return new EventResponse(event.getId(), event.getName(), event.getVenue(), event.getCity(),
                event.getDate(), event.getStatus(), event.getTiers().stream().map(TierResponse::from).toList());
    }
}
