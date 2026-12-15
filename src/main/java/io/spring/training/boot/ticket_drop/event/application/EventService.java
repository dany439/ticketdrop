package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateEventRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.application.view.EventViewMapper;
import io.spring.training.boot.ticket_drop.event.application.view.TierView;
import io.spring.training.boot.ticket_drop.event.application.view.TierViewMapper;
import io.spring.training.boot.ticket_drop.event.domain.*;
import io.spring.training.boot.ticket_drop.organization.domain.Organization;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationRepository;
import io.spring.training.boot.ticket_drop.shared.domain.ReferencedEntityNotFoundException;
import io.spring.training.boot.ticket_drop.venue.domain.Venue;
import io.spring.training.boot.ticket_drop.venue.domain.VenueRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventQueries eventQueries;
    private final OrganizationRepository organizationRepository;
    private final VenueRepository venueRepository;
    private final EventViewMapper eventViewMapper;
    private final TierViewMapper tierViewMapper;
    private final Clock clock;

    public EventService(EventRepository eventRepository, EventQueries eventQueries,
                        OrganizationRepository organizationRepository, VenueRepository venueRepository,
                        EventViewMapper eventViewMapper, TierViewMapper tierViewMapper, Clock clock) {
        this.eventRepository = eventRepository;
        this.eventQueries = eventQueries;
        this.organizationRepository = organizationRepository;
        this.venueRepository = venueRepository;
        this.eventViewMapper = eventViewMapper;
        this.tierViewMapper = tierViewMapper;
        this.clock = clock;
    }

    private Event eventRequestToEvent(CreateEventRequest request){
        return new Event(request.name(), request.date(),
                organizationRepository.findById(request.orgId()).orElseThrow(() -> new ReferencedEntityNotFoundException(Organization.class.getSimpleName(), request.orgId())),
                venueRepository.findById(request.venueId()).orElseThrow(() -> new ReferencedEntityNotFoundException(Venue.class.getSimpleName(), request.venueId())),
                request.category());
    }

    private TicketTier tierRequestToTier(CreateTierRequest request){
        return new TicketTier(request.name(), request.price(), request.capacity());
    }

    private Event load(UUID id) {
        return eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
    }

    @Transactional
    public EventView create(CreateEventRequest request){
        Event event = eventRepository.save(eventRequestToEvent(request));
        return eventViewMapper.toView(event);
    }

    public EventView getById(UUID id){
        return eventQueries.findDetails(id).orElseThrow(() -> new EventNotFoundException(id));
    }

    public Page<EventView> list(EventFilter filter, Pageable pageable){
        return eventQueries.search(filter, pageable);
    }

    @Transactional
    public TierView addTier(UUID eventId, CreateTierRequest request){
        Event event = load(eventId);
        TicketTier tier = tierRequestToTier(request);
        event.addTier(tier);
        eventRepository.save(event);
        return tierViewMapper.toView(tier);
    }

    @Transactional
    public void removeTier(UUID eventId, UUID tierId){
        load(eventId).removeTier(tierId);
    }

    @Transactional
    public EventView publish(UUID id){
        Event event = load(id);
        event.publish(OffsetDateTime.now(clock));
        return eventViewMapper.toView(event);
    }

    @Transactional
    public EventView cancel(UUID id){
        Event event = load(id);
        event.cancel();
        return eventViewMapper.toView(event);
    }
}
