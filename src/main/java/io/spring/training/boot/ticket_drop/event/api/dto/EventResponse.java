package io.spring.training.boot.ticket_drop.event.api.dto;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record EventResponse(UUID id, String name,
                            UUID orgId, String org,
                            UUID venueId, String venue, String city, String address,
                            OffsetDateTime date,
                            EventStatus status, List<TierResponse> tiers) {

    public static EventResponse from(Event event) {
        return new EventResponse(event.getId(), event.getName(),
                event.getOrganization().getId(), event.getOrganization().getName(),
                event.getVenue().getId(), event.getVenue().getName(), event.getVenue().getCity(), event.getVenue().getAddress(),
                event.getDate(),
                event.getStatus(), event.getTiers().stream().map(TierResponse::from).toList());
    }
}
