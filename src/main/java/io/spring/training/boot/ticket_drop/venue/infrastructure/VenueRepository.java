package io.spring.training.boot.ticket_drop.venue.infrastructure;

import io.spring.training.boot.ticket_drop.venue.domain.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenueRepository extends JpaRepository<Venue, UUID> {
}
