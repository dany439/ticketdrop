package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.application.view.EventViewMapper;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class PublishEventUseCase {

    private final EventRepository eventRepository;
    private final EventViewMapper eventViewMapper;
    private final Clock clock;

    public PublishEventUseCase(EventRepository eventRepository, EventViewMapper eventViewMapper, Clock clock) {
        this.eventRepository = eventRepository;
        this.eventViewMapper = eventViewMapper;
        this.clock = clock;
    }

    @Transactional
    public EventView execute(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.publish(OffsetDateTime.now(clock));
        return eventViewMapper.toView(event);
    }
}
