package io.spring.training.boot.ticket_drop.event.service;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateEventRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.EventResponse;
import io.spring.training.boot.ticket_drop.event.api.dto.TierResponse;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.event.repository.EventRepository;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationNotFoundException;
import io.spring.training.boot.ticket_drop.organization.repository.OrganizationRepository;
import io.spring.training.boot.ticket_drop.venue.domain.VenueNotFoundException;
import io.spring.training.boot.ticket_drop.venue.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;
    private final VenueRepository venueRepository;

    public EventService(EventRepository eventRepository, OrganizationRepository organizationRepository, VenueRepository venueRepository) {
        this.eventRepository = eventRepository;
        this.organizationRepository = organizationRepository;
        this.venueRepository = venueRepository;
    }

    private Event eventRequestToEvent(CreateEventRequest request){
        return new Event(request.name(), request.date(),
                organizationRepository.findById(request.orgId()).orElseThrow(() -> new OrganizationNotFoundException(request.orgId())),
                venueRepository.findById(request.venueId()).orElseThrow(() -> new VenueNotFoundException(request.venueId())));
    }

    private TicketTier tierRequestToTier(CreateTierRequest request){
        return new TicketTier(request.name(), request.price(), request.capacity());
    }

    @Transactional
    public EventResponse create(CreateEventRequest request){
        Event event = eventRequestToEvent(request);
        eventRepository.save(event);
        return EventResponse.from(event);
    }

    @Transactional(readOnly = true)
    public EventResponse getById(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        return EventResponse.from(event);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> list(String city, LocalDate from, LocalDate to, EventStatus status){
        List<Event> events = eventRepository.findAll();

        return events.stream().filter(event -> city == null || city.isBlank() || event.getVenue().getCity().equalsIgnoreCase(city))
                .filter(event -> from == null || !event.getDate().toLocalDate().isBefore(from))
                .filter(event -> to == null || !event.getDate().toLocalDate().isAfter(to))
                .filter(event -> status == null || event.getStatus() == status)
                .sorted(Comparator.comparing(Event::getDate))
                .map(EventResponse::from)
                .toList();
    }

    @Transactional
    public TierResponse addTier(UUID eventId, CreateTierRequest request){
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        TicketTier tier = tierRequestToTier(request);
        event.addTier(tier);
        eventRepository.flush();
        return TierResponse.from(tier);
    }

    @Transactional
    public void removeTier(UUID eventId, UUID tierId){
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        event.removeTier(tierId);
    }

    @Transactional
    public EventResponse publish(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.publish(OffsetDateTime.now());
        return EventResponse.from(event);
    }

    @Transactional
    public EventResponse cancel(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.cancel();
        return EventResponse.from(event);
    }
}
