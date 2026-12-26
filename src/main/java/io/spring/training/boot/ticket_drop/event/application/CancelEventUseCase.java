package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.application.view.EventViewMapper;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CancelEventUseCase {

    private final EventRepository eventRepository;
    private final EventViewMapper eventViewMapper;

    public CancelEventUseCase(EventRepository eventRepository, EventViewMapper eventViewMapper) {
        this.eventRepository = eventRepository;
        this.eventViewMapper = eventViewMapper;
    }

    public EventView execute(UUID id) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.cancel();
        return eventViewMapper.toView(event);
    }
}
