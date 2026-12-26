package io.spring.training.boot.ticket_drop.event.infrastructure;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Implements the domain port with JPA. The domain only sees EventRepository;
 * this class is the one place that knows how events are stored.
 */
@Repository
class JpaEventRepositoryAdapter implements EventRepository {

    private final SpringDataEventRepository springData;
    private final EntityManager entityManager;

    JpaEventRepositoryAdapter(SpringDataEventRepository springData, EntityManager entityManager) {
        this.springData = springData;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Event> findById(UUID id) {
        return springData.findById(id);
    }

    /**
     * New events are persisted; events already loaded in this transaction are just flushed.
     * The flush makes Hibernate assign ids to newly added tiers before the use case returns them.
     * (Spring Data's save() would merge() a loaded event, and merge copies new tiers instead of
     * giving the original objects their ids.)
     */
    @Override
    public Event save(Event event) {
        if (!entityManager.contains(event)) {
            entityManager.persist(event);
        }
        entityManager.flush();
        return event;
    }
}
