package io.spring.training.boot.ticket_drop.event.api.mapper;

import io.spring.training.boot.ticket_drop.event.api.dto.TierResponse;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TierMapper {
    TierResponse toResponse(TicketTier tier);
}
