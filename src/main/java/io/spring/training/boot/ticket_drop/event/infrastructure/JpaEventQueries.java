package io.spring.training.boot.ticket_drop.event.infrastructure;

import io.spring.training.boot.ticket_drop.event.application.EventFilter;
import io.spring.training.boot.ticket_drop.event.application.EventQueries;
import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.application.view.EventViewMapper;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Read-side adapter: Specifications and entity graphs stay here, callers only get views. */
@Repository
@Transactional(readOnly = true)
class JpaEventQueries implements EventQueries {

    private final SpringDataEventRepository springData;
    private final EventViewMapper mapper;

    JpaEventQueries(SpringDataEventRepository springData, EventViewMapper mapper) {
        this.springData = springData;
        this.mapper = mapper;
    }

    @Override
    public Optional<EventView> findDetails(UUID id) {
        return springData.findWithTiersById(id).map(mapper::toView);
    }

    @Override
    public Page<EventView> search(EventFilter filter, Pageable pageable) {
        Specification<Event> spec = Specification.unrestricted();
        if (filter.city() != null && !filter.city().isBlank())
            spec = spec.and(EventSpecification.inCity(filter.city()));

        if (filter.from() != null)
            spec = spec.and(EventSpecification.onOrAfter(filter.from()));

        if (filter.to() != null)
            spec = spec.and(EventSpecification.onOrBefore(filter.to()));

        if (filter.status() != null)
            spec = spec.and(EventSpecification.hasStatus(filter.status()));

        return springData.findAll(spec, pageable).map(mapper::toView);
    }
}
