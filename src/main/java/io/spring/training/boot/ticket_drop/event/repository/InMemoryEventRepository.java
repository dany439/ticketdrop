package io.spring.training.boot.ticket_drop.event.repository;

import io.spring.training.boot.ticket_drop.event.domain.Event;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryEventRepository {

    private final Map<UUID, Event> events = new ConcurrentHashMap<>();

    public void save(Event event){
        Objects.requireNonNull(event, "event must not be null");

        events.put(event.getId(), event);
    }

    public Optional<Event> findById(UUID id){
        return Optional.ofNullable(events.get(id));
    }

    public List<Event> findAll(){
        return List.copyOf(events.values());
    }
}
