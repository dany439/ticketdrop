package io.spring.training.boot.ticket_drop.event.service;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateEventRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.EventResponse;
import io.spring.training.boot.ticket_drop.event.api.dto.TierResponse;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.event.repository.InMemoryEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final InMemoryEventRepository eventRepository;

    public EventService(InMemoryEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    private Event eventRequestToEvent(CreateEventRequest request){
        return new Event(request.name(), request.venue(), request.city(), request.date());
    }

    private TicketTier tierRequestToTier(CreateTierRequest request){
        return new TicketTier(request.name(), request.price(), request.capacity());
    }

    public EventResponse create(CreateEventRequest request){
        Event event = eventRequestToEvent(request);
        eventRepository.save(event);
        return EventResponse.from(event);
    }

    public EventResponse getById(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        return EventResponse.from(event);
    }

    public List<EventResponse> list(String city, LocalDate from, LocalDate to, EventStatus status){
        List<Event> events = eventRepository.findAll();

        return events.stream().filter(event -> city == null || city.isBlank() || event.getCity().equalsIgnoreCase(city))
                .filter(event -> from == null || !event.getDate().toLocalDate().isBefore(from))
                .filter(event -> to == null || !event.getDate().toLocalDate().isAfter(to))
                .filter(event -> status == null || event.getStatus() == status)
                .sorted(Comparator.comparing(Event::getDate))
                .map(EventResponse::from)
                .toList();
    }

    public TierResponse addTier(UUID eventId, CreateTierRequest request){
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        TicketTier tier = tierRequestToTier(request);
        event.addTier(tier);
        eventRepository.save(event);
        return TierResponse.from(tier);
    }

    public void removeTier(UUID eventId, UUID tierId){
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        event.removeTier(tierId);
        eventRepository.save(event);
    }

    public EventResponse publish(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.publish(LocalDateTime.now());
        eventRepository.save(event);
        return EventResponse.from(event);
    }

    public EventResponse cancel(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.cancel();
        eventRepository.save(event);
        return EventResponse.from(event);
    }
}
