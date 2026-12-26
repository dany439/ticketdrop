package io.spring.training.boot.ticket_drop.event.infrastructure;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class EventSpecification {

    public static Specification<Event> hasStatus(EventStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Event> inCity (String city){
        return (root, query, cb) -> cb.equal(cb.lower(root.get("venue").get("city")), city.toLowerCase());
    }

    public static Specification<Event> onOrAfter(LocalDate from) {
        OffsetDateTime start = from.atStartOfDay().atOffset(ZoneOffset.UTC);
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), start);
    }

    public static Specification<Event> onOrBefore(LocalDate to) {
        OffsetDateTime endExclusive = to.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        return (root, query, cb) -> cb.lessThan(root.get("date"), endExclusive);
    }

    private EventSpecification() {
    }
}
