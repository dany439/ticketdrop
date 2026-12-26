package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.application.command.CreateEventCommand;
import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.application.view.EventViewMapper;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import io.spring.training.boot.ticket_drop.organization.domain.Organization;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationRepository;
import io.spring.training.boot.ticket_drop.shared.domain.ReferencedEntityNotFoundException;
import io.spring.training.boot.ticket_drop.venue.domain.Venue;
import io.spring.training.boot.ticket_drop.venue.domain.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CreateEventUseCase {

    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;
    private final VenueRepository venueRepository;
    private final EventViewMapper eventViewMapper;

    public CreateEventUseCase(EventRepository eventRepository, OrganizationRepository organizationRepository,
                              VenueRepository venueRepository, EventViewMapper eventViewMapper) {
        this.eventRepository = eventRepository;
        this.organizationRepository = organizationRepository;
        this.venueRepository = venueRepository;
        this.eventViewMapper = eventViewMapper;
    }

    public EventView execute(CreateEventCommand command) {
        Organization organization = organizationRepository.findById(command.orgId())
                .orElseThrow(() -> new ReferencedEntityNotFoundException(Organization.class.getSimpleName(), command.orgId()));
        Venue venue = venueRepository.findById(command.venueId())
                .orElseThrow(() -> new ReferencedEntityNotFoundException(Venue.class.getSimpleName(), command.venueId()));

        Event event = new Event(command.name(), command.date(), organization, venue, command.category());
        return eventViewMapper.toView(eventRepository.save(event));
    }
}
