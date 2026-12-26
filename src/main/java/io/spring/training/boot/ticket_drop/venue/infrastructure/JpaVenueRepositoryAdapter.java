package io.spring.training.boot.ticket_drop.venue.infrastructure;

import io.spring.training.boot.ticket_drop.venue.domain.Venue;
import io.spring.training.boot.ticket_drop.venue.domain.VenueRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
class JpaVenueRepositoryAdapter implements VenueRepository {

    private final SpringDataVenueRepository springData;

    JpaVenueRepositoryAdapter(SpringDataVenueRepository springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Venue> findById(UUID id) {
        return springData.findById(id);
    }
}
