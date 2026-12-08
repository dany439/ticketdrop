package io.spring.training.boot.ticket_drop.event.api;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateEventRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.EventResponse;
import io.spring.training.boot.ticket_drop.event.api.dto.TierResponse;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;
import io.spring.training.boot.ticket_drop.event.service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    @Autowired
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request) {
        var response = eventService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> findById(@PathVariable UUID id) {
        var response = eventService.getById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> findAll(@RequestParam(required = false) String city,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                                       @RequestParam(required = false) EventStatus status) {
        var response = eventService.list(city, from, to, status);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/tiers")
    public ResponseEntity<TierResponse> addTier(@PathVariable UUID id, @Valid @RequestBody CreateTierRequest request) {
        var response = eventService.addTier(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{tierId}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("/{id}/tiers/{tierId}")
    public ResponseEntity<Void> removeTier(@PathVariable UUID id, @PathVariable UUID tierId) {
        eventService.removeTier(id, tierId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publish(@PathVariable UUID id) {
        var response = eventService.publish(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancel(@PathVariable UUID id) {
        var response = eventService.cancel(id);
        return ResponseEntity.ok(response);
    }

}
