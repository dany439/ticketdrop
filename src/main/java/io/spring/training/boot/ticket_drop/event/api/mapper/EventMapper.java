package io.spring.training.boot.ticket_drop.event.api.mapper;

import io.spring.training.boot.ticket_drop.event.api.dto.EventResponse;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = TierMapper.class)
public interface EventMapper {

    @Mapping(source = "organization.id", target = "orgId")
    @Mapping(source = "organization.name", target = "org")
    @Mapping(source = "venue.id", target = "venueId")
    @Mapping(source = "venue.name", target = "venue")
    @Mapping(source = "venue.city", target = "city")
    @Mapping(source = "venue.address", target = "address")
    EventResponse toResponse(Event event);

}
