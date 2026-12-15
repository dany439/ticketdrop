package io.spring.training.boot.ticket_drop.event.api;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateEventRequest;
import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.application.EventFilter;
import io.spring.training.boot.ticket_drop.event.application.view.EventView;
import io.spring.training.boot.ticket_drop.event.application.view.TierView;
import io.spring.training.boot.ticket_drop.event.domain.EventStatus;
import io.spring.training.boot.ticket_drop.event.application.AddTierUseCase;
import io.spring.training.boot.ticket_drop.event.application.CancelEventUseCase;
import io.spring.training.boot.ticket_drop.event.application.CreateEventUseCase;
import io.spring.training.boot.ticket_drop.event.application.EventQueryService;
import io.spring.training.boot.ticket_drop.event.application.PublishEventUseCase;
import io.spring.training.boot.ticket_drop.event.application.RemoveTierUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

@Tag(name = "Events", description = "Create events, manage their ticket tiers, publish and cancel them")
@RestController
@RequestMapping("/events")
public class EventController {

    private final CreateEventUseCase createEvent;
    private final AddTierUseCase addTier;
    private final RemoveTierUseCase removeTier;
    private final PublishEventUseCase publishEvent;
    private final CancelEventUseCase cancelEvent;
    private final EventQueryService eventQueries;

    public EventController(CreateEventUseCase createEvent, AddTierUseCase addTier, RemoveTierUseCase removeTier,
                           PublishEventUseCase publishEvent, CancelEventUseCase cancelEvent, EventQueryService eventQueries) {
        this.createEvent = createEvent;
        this.addTier = addTier;
        this.removeTier = removeTier;
        this.publishEvent = publishEvent;
        this.cancelEvent = cancelEvent;
        this.eventQueries = eventQueries;
    }

    @Operation(summary = "Create an event", description = "Creates an event in DRAFT status. The Location header points to the new event.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<EventView> createEvent(@Valid @RequestBody CreateEventRequest request) {
        var response = createEvent.execute(request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Get an event by id", description = "Returns the event with its ticket tiers.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event found"),
            @ApiResponse(responseCode = "400", description = "Malformed id", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<EventView> findById(@PathVariable UUID id) {
        var response = eventQueries.getById(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "List events", description = "All filters are optional. Dates are ISO (yyyy-MM-dd) and inclusive; city is case-insensitive. Paged: page is 0-based, size defaults to 20 (max 100), sort is field,direction, e.g. date,desc or name,asc. Default sort is date ascending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching events"),
            @ApiResponse(responseCode = "400", description = "Invalid date, status or sort property", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public ResponseEntity<PagedModel<EventView>> findAll(@RequestParam(required = false) String city,
                                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                                             @RequestParam(required = false) EventStatus status,
                                                             @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        var page = eventQueries.list(new EventFilter(city, from, to, status), pageable);
        return ResponseEntity.ok(new PagedModel<>(page));
    }

    @Operation(summary = "Add a ticket tier", description = "Only allowed while the event is DRAFT. Tier names must be unique per event (case-insensitive).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tier created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Event is not DRAFT, or a tier with that name exists", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/tiers")
    public ResponseEntity<TierView> addTier(@PathVariable UUID id, @Valid @RequestBody CreateTierRequest request) {
        var response = addTier.execute(id, request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{tierId}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Remove a ticket tier", description = "Only allowed while the event is DRAFT.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tier removed"),
            @ApiResponse(responseCode = "404", description = "Event or tier not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Event is not DRAFT", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}/tiers/{tierId}")
    public ResponseEntity<Void> removeTier(@PathVariable UUID id, @PathVariable UUID tierId) {
        removeTier.execute(id, tierId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Publish an event", description = "Requires a DRAFT event with at least one tier and a date in the future.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event published"),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Event is not DRAFT, has no tiers, or its date has passed", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/publish")
    public ResponseEntity<EventView> publish(@PathVariable UUID id) {
        var response = publishEvent.execute(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cancel an event", description = "Any event that is not already cancelled can be cancelled.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event cancelled"),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Event is already cancelled", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/cancel")
    public ResponseEntity<EventView> cancel(@PathVariable UUID id) {
        var response = cancelEvent.execute(id);
        return ResponseEntity.ok(response);
    }

}
