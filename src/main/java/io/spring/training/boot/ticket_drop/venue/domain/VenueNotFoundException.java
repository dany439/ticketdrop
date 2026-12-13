package io.spring.training.boot.ticket_drop.venue.domain;

import java.util.UUID;

public class VenueNotFoundException extends RuntimeException {
    public VenueNotFoundException(UUID id) {
        super("Venue " + id + " not found");
    }
}