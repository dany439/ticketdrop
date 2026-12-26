package io.spring.training.boot.ticket_drop.order.api;

import io.spring.training.boot.ticket_drop.order.api.dto.ConfirmHoldRequest;
import io.spring.training.boot.ticket_drop.order.application.PlaceOrderUseCase;
import io.spring.training.boot.ticket_drop.order.application.command.PlaceOrderCommand;
import io.spring.training.boot.ticket_drop.order.application.view.OrderView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Holds", description = "Turn held seats into an order")
@RestController
@RequestMapping("/holds")
public class HoldController {

    private final PlaceOrderUseCase placeOrder;

    public HoldController(PlaceOrderUseCase placeOrder) {
        this.placeOrder = placeOrder;
    }

    @Operation(summary = "Confirm a hold", description = "Places the order for the held seats. The price is worked out now, from the tier's pricing type. The body is optional.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Order placed"),
            @ApiResponse(responseCode = "400", description = "Malformed id or invalid body", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Hold not found", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Hold expired or already confirmed, or unknown promo code", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderView> confirm(@PathVariable UUID id, @Valid @RequestBody(required = false) ConfirmHoldRequest request) {
        String promoCode = request == null ? null : request.promoCode();
        var response = placeOrder.execute(new PlaceOrderCommand(id, promoCode));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
