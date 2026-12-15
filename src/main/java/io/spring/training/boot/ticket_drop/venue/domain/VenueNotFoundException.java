package io.spring.training.boot.ticket_drop.venue.domain;

import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;

import java.util.UUID;

public class VenueNotFoundException extends NotFoundException {
    public VenueNotFoundException(UUID id) {
        super("Venue " + id + " not found");
    }
}