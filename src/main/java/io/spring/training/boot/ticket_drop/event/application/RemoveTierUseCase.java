package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RemoveTierUseCase {

    private final EventRepository eventRepository;

    public RemoveTierUseCase(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public void execute(UUID eventId, UUID tierId) {
        eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId))
                .removeTier(tierId);
    }
}
