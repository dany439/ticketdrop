package io.spring.training.boot.ticket_drop.event.application.view;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = TierViewMapper.class)
public interface EventViewMapper {

    @Mapping(source = "organization.id", target = "orgId")
    @Mapping(source = "organization.name", target = "org")
    @Mapping(source = "venue.id", target = "venueId")
    @Mapping(source = "venue.name", target = "venue")
    @Mapping(source = "venue.city", target = "city")
    @Mapping(source = "venue.address", target = "address")
    EventView toView(Event event);

}
