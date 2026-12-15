package io.spring.training.boot.ticket_drop.venue.infrastructure;

import io.spring.training.boot.ticket_drop.venue.domain.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface SpringDataVenueRepository extends JpaRepository<Venue, UUID> {
}
