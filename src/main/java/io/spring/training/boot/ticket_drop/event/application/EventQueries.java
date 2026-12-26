package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Read side (CQRS-lite): returns views straight from the database, never aggregates.
 * Lives in application, not domain, because it speaks in views and paging, not domain rules.
 */
public interface EventQueries {
    Optional<EventView> findDetails(UUID id);

    Page<EventView> search(EventFilter filter, Pageable pageable);
}
