package io.spring.training.boot.ticket_drop.venue.domain;

import java.util.Optional;
import java.util.UUID;

public interface VenueRepository {
    Optional<Venue> findById(UUID id);
}
