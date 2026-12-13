package io.spring.training.boot.ticket_drop.event.api.dto;

import io.spring.training.boot.ticket_drop.event.domain.EventCategory;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record EventResponse(UUID id, String name,
                            UUID orgId, String org,
                            UUID venueId, String venue, String city, String address,
                            OffsetDateTime date,
                            EventStatus status, EventCategory category, List<TierResponse> tiers) {

}
