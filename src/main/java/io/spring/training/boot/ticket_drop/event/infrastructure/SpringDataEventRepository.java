package io.spring.training.boot.ticket_drop.event.infrastructure;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

interface SpringDataEventRepository extends JpaRepository<Event, UUID>, JpaSpecificationExecutor<Event> {
    @EntityGraph(attributePaths = {"tiers", "venue", "organization"})
    Optional<Event> findWithTiersById(UUID id);
}
