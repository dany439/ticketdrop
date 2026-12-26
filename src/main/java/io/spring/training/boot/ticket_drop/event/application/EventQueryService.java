package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.domain.EventNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Read side: no aggregates, no rules, just views. The transaction lives in the EventQueries adapter. */
@Service
public class EventQueryService {

    private final EventQueries eventQueries;

    public EventQueryService(EventQueries eventQueries) {
        this.eventQueries = eventQueries;
    }

    public EventView getById(UUID id) {
        return eventQueries.findDetails(id).orElseThrow(() -> new EventNotFoundException(id));
    }

    public Page<EventView> list(EventFilter filter, Pageable pageable) {
        return eventQueries.search(filter, pageable);
    }
}
