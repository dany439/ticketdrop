package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.application.command.AddTierCommand;
import io.spring.training.boot.ticket_drop.event.application.view.TierView;
import io.spring.training.boot.ticket_drop.event.application.view.TierViewMapper;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AddTierUseCase {

    private final EventRepository eventRepository;
    private final TierViewMapper tierViewMapper;

    public AddTierUseCase(EventRepository eventRepository, TierViewMapper tierViewMapper) {
        this.eventRepository = eventRepository;
        this.tierViewMapper = tierViewMapper;
    }

    public TierView execute(UUID eventId, AddTierCommand command) {
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        TicketTier tier = new TicketTier(command.name(), command.price(), command.capacity());
        if (command.earlyBird() != null)
            tier.useEarlyBird(command.earlyBird().price(), command.earlyBird().until());
        command.promoCodes().forEach(tier::addPromoCode);
        event.addTier(tier);
        eventRepository.save(event); // flushes, so the new tier has its id
        return tierViewMapper.toView(tier);
    }
}
