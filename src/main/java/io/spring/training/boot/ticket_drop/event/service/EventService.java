package io.spring.training.boot.ticket_drop.event.service;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateEventRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.EventResponse;
import io.spring.training.boot.ticket_drop.event.api.dto.TierResponse;
import io.spring.training.boot.ticket_drop.event.api.mapper.EventMapper;
import io.spring.training.boot.ticket_drop.event.api.mapper.TierMapper;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.event.repository.EventRepository;
import io.spring.training.boot.ticket_drop.event.repository.EventSpecification;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationNotFoundException;
import io.spring.training.boot.ticket_drop.organization.repository.OrganizationRepository;
import io.spring.training.boot.ticket_drop.venue.domain.VenueNotFoundException;
import io.spring.training.boot.ticket_drop.venue.repository.VenueRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;
    private final VenueRepository venueRepository;
    private final EventMapper eventMapper;
    private final TierMapper tierMapper;

    public EventService(EventRepository eventRepository, OrganizationRepository organizationRepository, VenueRepository venueRepository, EventMapper eventMapper, TierMapper tierMapper) {
        this.eventRepository = eventRepository;
        this.organizationRepository = organizationRepository;
        this.venueRepository = venueRepository;
        this.eventMapper = eventMapper;
        this.tierMapper = tierMapper;
    }

    private Event eventRequestToEvent(CreateEventRequest request){
        return new Event(request.name(), request.date(),
                organizationRepository.findById(request.orgId()).orElseThrow(() -> new OrganizationNotFoundException(request.orgId())),
                venueRepository.findById(request.venueId()).orElseThrow(() -> new VenueNotFoundException(request.venueId())),
                request.category());
    }

    private TicketTier tierRequestToTier(CreateTierRequest request){
        return new TicketTier(request.name(), request.price(), request.capacity());
    }

    @Transactional
    public EventResponse create(CreateEventRequest request){
        Event event = eventRequestToEvent(request);
        eventRepository.save(event);
        return eventMapper.toResponse(event);
    }

    @Transactional(readOnly = true)
    public EventResponse getById(UUID id){
        Event event = eventRepository.findWithTiersById(id).orElseThrow(() -> new EventNotFoundException(id));
        return eventMapper.toResponse(event);
    }

    @Transactional(readOnly = true)
    public PagedModel<EventResponse> list(String city, LocalDate from, LocalDate to, EventStatus status, Pageable pageable){
        Specification<Event> spec = Specification.unrestricted();
        if ((city != null) && !city.isBlank())
            spec = spec.and(EventSpecification.inCity(city));

        if (from != null)
            spec = spec.and(EventSpecification.onOrAfter(from));

        if (to != null)
            spec = spec.and(EventSpecification.onOrBefore(to));

        if (status != null)
            spec = spec.and(EventSpecification.hasStatus(status));

        Page<Event> page = eventRepository.findAll(spec, pageable);

        return new PagedModel<>(page.map(eventMapper::toResponse));
    }

    @Transactional
    public TierResponse addTier(UUID eventId, CreateTierRequest request){
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
        TicketTier tier = tierRequestToTier(request);
        event.addTier(tier);
        eventRepository.flush();
        return tierMapper.toResponse(tier);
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
        return eventMapper.toResponse(event);
    }

    @Transactional
    public EventResponse cancel(UUID id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        event.cancel();
        return eventMapper.toResponse(event);
    }
}
