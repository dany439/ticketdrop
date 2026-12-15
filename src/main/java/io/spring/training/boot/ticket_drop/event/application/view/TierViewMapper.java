package io.spring.training.boot.ticket_drop.event.application.view;

import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TierViewMapper {
    TierView toView(TicketTier tier);
}
